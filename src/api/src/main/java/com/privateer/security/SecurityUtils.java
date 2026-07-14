package com.privateer.security;

import com.privateer.security.AclEnums.Role;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Component
public class SecurityUtils {

    @Value("${privateer.super-admins:admin}")
    private String superAdminsEnv;

    public UserSession getSession(HttpServletRequest request) {
        return RedisSessionFilter.getSession(request);
    }

    public UserSession requireSession(HttpServletRequest request) {
        UserSession session = getSession(request);
        if (session == null || session.getUid() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        return session;
    }

    public Integer requireUserId(HttpServletRequest request) {
        return requireSession(request).getUid();
    }

    public Role getUserRole(HttpServletRequest request) {
        UserSession session = getSession(request);
        if (session == null || session.getUsername() == null) {
            return null;
        }
        List<String> superAdmins = Arrays.stream(superAdminsEnv.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        if (superAdmins.contains(session.getUsername())) {
            return Role.SUPER_ADMIN;
        }
        if (Boolean.TRUE.equals(session.getAdministrator())) {
            return Role.ADMIN;
        }
        if (Boolean.TRUE.equals(session.getTeamCaptain())) {
            return Role.TEAM_CAPTAIN;
        }
        return Role.USER;
    }

    public boolean isConsideredAdmin(HttpServletRequest request) {
        Role role = getUserRole(request);
        return role == Role.SUPER_ADMIN || role == Role.ADMIN;
    }

    public void requireAdmin(HttpServletRequest request) {
        if (!isConsideredAdmin(request)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins may perform this action");
        }
    }
}
