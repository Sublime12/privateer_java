package com.privateer.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;

@Component
public class RedisSessionFilter extends OncePerRequestFilter {

    public static final String SESSION_ATTR = "USER_SESSION";
    public static final String SID_ATTR = "SESSION_ID";
    public static final String DIRTY_ATTR = "SESSION_DIRTY";
    public static final String CLEAR_COOKIE_ATTR = "SESSION_CLEAR_COOKIE";

    @Value("${privateer.session.cookie-name:session}")
    private String cookieName;

    private final RedisSessionService sessionService;

    public RedisSessionFilter(RedisSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String sid = null;
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookieName.equals(cookie.getName())) {
                    sid = cookie.getValue();
                    break;
                }
            }
        }

        UserSession session = null;
        if (sid != null && !sid.isBlank()) {
            session = sessionService.getSession(sid);
        }

        request.setAttribute(SID_ATTR, sid);
        request.setAttribute(SESSION_ATTR, session);

        SessionResponseWrapper responseWrapper = new SessionResponseWrapper(response, request);

        try {
            filterChain.doFilter(request, responseWrapper);
        } finally {
            responseWrapper.onBeforeCommit();
        }
    }

    private class SessionResponseWrapper extends HttpServletResponseWrapper {
        private final HttpServletRequest request;
        private boolean committed = false;

        public SessionResponseWrapper(HttpServletResponse response, HttpServletRequest request) {
            super(response);
            this.request = request;
        }

        public synchronized void onBeforeCommit() {
            if (committed) {
                return;
            }
            committed = true;

            Boolean clearCookie = (Boolean) request.getAttribute(CLEAR_COOKIE_ATTR);
            Boolean isDirty = (Boolean) request.getAttribute(DIRTY_ATTR);
            String currentSid = (String) request.getAttribute(SID_ATTR);
            UserSession currentSession = (UserSession) request.getAttribute(SESSION_ATTR);

            if (Boolean.TRUE.equals(clearCookie)) {
                if (currentSid != null) {
                    sessionService.deleteSession(currentSid);
                }
                String cookieHeader = String.format("%s=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax", cookieName);
                if (isHttps(request)) {
                    cookieHeader += "; Secure";
                }
                super.addHeader("Set-Cookie", cookieHeader);
            } else if (Boolean.TRUE.equals(isDirty) && currentSession != null) {
                if (currentSid == null || currentSid.isBlank()) {
                    currentSid = sessionService.generateSid();
                    request.setAttribute(SID_ATTR, currentSid);
                }
                sessionService.saveSession(currentSid, currentSession);

                long ttl = sessionService.getSessionTtlSeconds();
                String cookieHeader = String.format("%s=%s; Path=/; Max-Age=%d; HttpOnly; SameSite=Lax",
                        cookieName, currentSid, ttl);
                if (isHttps(request)) {
                    cookieHeader += "; Secure";
                }
                super.addHeader("Set-Cookie", cookieHeader);
            }
        }

        private boolean isHttps(HttpServletRequest req) {
            String proto = req.getHeader("X-Forwarded-Proto");
            return req.isSecure() || "https".equalsIgnoreCase(proto);
        }

        @Override
        public ServletOutputStream getOutputStream() throws IOException {
            onBeforeCommit();
            return super.getOutputStream();
        }

        @Override
        public PrintWriter getWriter() throws IOException {
            onBeforeCommit();
            return super.getWriter();
        }

        @Override
        public void flushBuffer() throws IOException {
            onBeforeCommit();
            super.flushBuffer();
        }

        @Override
        public void sendError(int sc, String msg) throws IOException {
            onBeforeCommit();
            super.sendError(sc, msg);
        }

        @Override
        public void sendError(int sc) throws IOException {
            onBeforeCommit();
            super.sendError(sc);
        }

        @Override
        public void sendRedirect(String location) throws IOException {
            onBeforeCommit();
            super.sendRedirect(location);
        }
    }

    public static UserSession getSession(HttpServletRequest request) {
        return (UserSession) request.getAttribute(SESSION_ATTR);
    }

    public static void setSession(HttpServletRequest request, UserSession session, RedisSessionService service) {
        String currentSid = (String) request.getAttribute(SID_ATTR);
        if (currentSid != null && !currentSid.isBlank()) {
            service.deleteSession(currentSid);
        }
        String newSid = service.generateSid();
        request.setAttribute(SID_ATTR, newSid);
        request.setAttribute(SESSION_ATTR, session);
        request.setAttribute(DIRTY_ATTR, true);
    }

    public static void clearSession(HttpServletRequest request) {
        request.setAttribute(SESSION_ATTR, null);
        request.setAttribute(CLEAR_COOKIE_ATTR, true);
    }
}
