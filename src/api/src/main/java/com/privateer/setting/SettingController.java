package com.privateer.setting;

import com.privateer.auth.ChangePasswordRequest;
import com.privateer.auth.ProfileRequest;
import com.privateer.auth.User;
import com.privateer.auth.UserRepository;
import com.privateer.auth.UserService;
import com.privateer.security.RedisSessionFilter;
import com.privateer.security.RedisSessionService;
import com.privateer.security.SecurityUtils;
import com.privateer.security.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@RestController
@RequestMapping("/settings")
public class SettingController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final SecurityUtils securityUtils;
    private final RedisSessionService sessionService;

    public SettingController(UserRepository userRepository, UserService userService, SecurityUtils securityUtils, RedisSessionService sessionService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.securityUtils = securityUtils;
        this.sessionService = sessionService;
    }

    @PostMapping("/profile")
    public ResponseEntity<Void> updateProfile(HttpServletRequest request, @RequestBody ProfileRequest profile) {
        Integer uid = securityUtils.requireUserId(request);
        User current = userRepository.findById(uid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated"));

        Optional<User> existingWithNewName = userRepository.findByUsername(profile.getUsername());
        if (existingWithNewName.isPresent() && !existingWithNewName.get().getId().equals(uid)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "The username is taken.");
        }

        current.setUsername(profile.getUsername());
        current.setAffiliation(profile.getAffiliation());
        userRepository.save(current);

        UserSession session = securityUtils.getSession(request);
        if (session != null) {
            session.setUsername(profile.getUsername());
            session.setAffiliation(profile.getAffiliation());
            RedisSessionFilter.setSession(request, session, sessionService);
        }

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password")
    public ResponseEntity<Void> changePassword(HttpServletRequest request, @RequestBody ChangePasswordRequest data) {
        Integer uid = securityUtils.requireUserId(request);
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated"));

        if (!userService.getPasswordEncoder().matches(data.getCurrentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }

        if (userService.getPasswordEncoder().matches(data.getNewPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be different from the current password.");
        }

        user.setPasswordHash(userService.getPasswordEncoder().encode(data.getNewPassword()));
        userRepository.save(user);

        UserSession session = securityUtils.getSession(request);
        if (session != null) {
            RedisSessionFilter.setSession(request, session, sessionService);
        }

        return ResponseEntity.noContent().build();
    }
}
