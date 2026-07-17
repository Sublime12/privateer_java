package com.privateer.auth;

import com.privateer.security.RedisSessionFilter;
import com.privateer.security.RedisSessionService;
import com.privateer.security.UserSession;
import com.privateer.websocket.NotificationWebSocketHandler;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RedisSessionService redisSessionService;
    private final NotificationWebSocketHandler webSocketHandler;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository,
                       RedisSessionService redisSessionService,
                       NotificationWebSocketHandler webSocketHandler) {
        this.userRepository = userRepository;
        this.redisSessionService = redisSessionService;
        this.webSocketHandler = webSocketHandler;
    }

    public BCryptPasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User getByUsernameOrThrow(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find user"));
    }

    @Transactional
    public User registerUserAndLogin(HttpServletRequest request, String username, String password, Boolean admin) {
        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username taken");
        }

        String hash = passwordEncoder.encode(password);
        User user = new User(username, hash, admin);
        user = userRepository.save(user);

        makeSession(request, user);
        return user;
    }

    public void makeSession(HttpServletRequest request, User user) {
        UserSession userSession = new UserSession(
                user.getId(),
                user.getUsername(),
                user.getAffiliation(),
                user.getAdministrator(),
                user.getTeam(),
                user.getTeamCaptain()
        );
        RedisSessionFilter.setSession(request, userSession, redisSessionService);
    }

    @Transactional
    public User updateUser(String username, String team, Boolean teamCaptain, Boolean admin) {
        User user = getByUsernameOrThrow(username);
        String oldTeam = user.getTeam();

        if (team != null) user.setTeam(team.isBlank() ? null : team);
        if (teamCaptain != null) user.setTeamCaptain(teamCaptain);
        if (admin != null) user.setAdministrator(admin);

        user = userRepository.save(user);

        String newTeam = user.getTeam();
        if (newTeam != null && !newTeam.equals(oldTeam)) {
            Map<String, Object> meta = new HashMap<>();
            meta.put("team", newTeam);
            webSocketHandler.updateMetaForUsername(username, meta);

            Map<String, Object> event = new HashMap<>();
            event.put("type", "team_member_joined");
            event.put("team", newTeam);
            event.put("username", username);
            webSocketHandler.broadcast(event);
        }

        return user;
    }
}
