package com.privateer.auth;

import com.privateer.security.RedisSessionFilter;
import com.privateer.security.SecurityUtils;
import com.privateer.security.UserSession;
import com.privateer.team.TeamMemberDTO;
import com.privateer.team.TeamService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final TeamService teamService;
    private final SecurityUtils securityUtils;

    public AuthController(UserService userService, TeamService teamService, SecurityUtils securityUtils) {
        this.userService = userService;
        this.teamService = teamService;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<MeOut> login(HttpServletRequest request, @RequestBody LoginFormRequest body) {
        if (body.getUsername() == null || body.getPassword() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authentication");
        }
        User user = userService.findByUsername(body.getUsername()).orElse(null);
        if (user == null || !userService.getPasswordEncoder().matches(body.getPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authentication");
        }

        userService.makeSession(request, user);
        return ResponseEntity.ok(new MeOut(user));
    }

    @GetMapping("/me")
    public ResponseEntity<MeOut> me(HttpServletRequest request) {
        UserSession session = securityUtils.getSession(request);
        if (session == null || session.getUsername() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        User user = userService.getByUsernameOrThrow(session.getUsername());
        return ResponseEntity.ok(new MeOut(user));
    }

    @GetMapping("/team")
    public ResponseEntity<List<TeamMemberDTO>> team(HttpServletRequest request) {
        UserSession session = securityUtils.getSession(request);
        if (session == null || session.getTeam() == null || session.getTeam().isBlank()) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(teamService.getMembers(session.getTeam()));
    }

    @PostMapping("/register")
    public ResponseEntity<UserOut> register(HttpServletRequest request, @RequestBody RegisterRequest body) {
        if (body.getUsername() == null || body.getUsername().length() < 3 || body.getUsername().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid username length");
        }
        if (body.getPassword() == null || body.getPassword().length() < 8 || body.getPassword().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password length");
        }

        User user = userService.registerUserAndLogin(request, body.getUsername(), body.getPassword(), false);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserOut(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        RedisSessionFilter.clearSession(request);
        return ResponseEntity.noContent().build();
    }
}
