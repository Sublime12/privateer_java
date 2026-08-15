package com.privateer.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.privateer.security.RedisSessionService;
import com.privateer.security.UserSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.HttpCookie;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private final ConcurrentHashMap<WebSocketSession, Map<String, Object>> connections = new ConcurrentHashMap<>();
    private final RedisSessionService sessionService;
    private final ObjectMapper objectMapper;

    @Value("${privateer.session.cookie-name:session}")
    private String cookieName;

    public NotificationWebSocketHandler(RedisSessionService sessionService, ObjectMapper objectMapper) {
        this.sessionService = sessionService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String team = null;
        String username = null;

        try {
            List<String> cookieHeaders = session.getHandshakeHeaders().get("cookie");
            if (cookieHeaders != null) {
                for (String header : cookieHeaders) {
                    List<HttpCookie> cookies = HttpCookie.parse(header);
                    for (HttpCookie cookie : cookies) {
                        if (cookieName.equals(cookie.getName())) {
                            String sid = cookie.getValue();
                            UserSession userSession = sessionService.getSession(sid);
                            if (userSession != null) {
                                team = userSession.getTeam();
                                username = userSession.getUsername();
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Error parsing session cookie for websocket: {}", e.getMessage());
        }

        Map<String, Object> meta = new HashMap<>();
        if (team != null) meta.put("team", team);
        if (username != null) meta.put("username", username);

        connections.put(session, meta);
        log.info("WebSocket connected: {}, meta: {}", session.getId(), meta);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        connections.remove(session);
        log.info("WebSocket disconnected: {}", session.getId());
    }

    public void updateMetaForUsername(String username, Map<String, Object> newMeta) {
        for (Map<String, Object> meta : connections.values()) {
            if (username.equals(meta.get("username"))) {
                meta.putAll(newMeta);
            }
        }
    }

    public void broadcast(Map<String, Object> event) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(event);
            TextMessage textMessage = new TextMessage(jsonMessage);
            Object targetTeam = event.get("team");

            List<WebSocketSession> toRemove = new ArrayList<>();
            for (Map.Entry<WebSocketSession, Map<String, Object>> entry : connections.entrySet()) {
                WebSocketSession ws = entry.getKey();
                Map<String, Object> meta = entry.getValue();

                if (targetTeam != null && !targetTeam.equals(meta.get("team"))) {
                    continue;
                }

                try {
                    if (ws.isOpen()) {
                        ws.sendMessage(textMessage);
                    }
                } catch (Exception e) {
                    toRemove.add(ws);
                }
            }

            for (WebSocketSession ws : toRemove) {
                connections.remove(ws);
            }
        } catch (Exception e) {
            log.error("Failed to broadcast websocket event", e);
        }
    }
}
