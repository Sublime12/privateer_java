package com.privateer.team;

import com.privateer.auth.MeOut;
import com.privateer.auth.User;
import com.privateer.auth.UserRepository;
import com.privateer.auth.UserService;
import com.privateer.security.AclEnums.Role;
import com.privateer.security.RedisSessionFilter;
import com.privateer.security.RedisSessionService;
import com.privateer.security.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TeamService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final RedisSessionService sessionService;

    public TeamService(UserRepository userRepository, UserService userService, RedisSessionService sessionService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.sessionService = sessionService;
    }

    public List<TeamDTO> listTeams() {
        List<User> users = userRepository.findAll();
        Map<String, Long> counts = users.stream()
                .filter(u -> u.getTeam() != null && !u.getTeam().isBlank())
                .collect(Collectors.groupingBy(User::getTeam, Collectors.counting()));

        List<TeamDTO> res = new ArrayList<>();
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            res.add(new TeamDTO(entry.getKey(), entry.getValue()));
        }
        return res;
    }

    public List<TeamMemberDTO> getMembers(String teamName) {
        List<User> members = userRepository.findByTeam(teamName);
        return members.stream().map(u -> new TeamMemberDTO(u.getUsername(), u.getTeamCaptain())).toList();
    }

    @Transactional
    public MeOut createTeam(HttpServletRequest request, String teamName, String currentUsername) {
        if (teamName == null || teamName.length() < 3 || teamName.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid team name length");
        }

        List<User> existingTeam = userRepository.findByTeam(teamName);
        if (!existingTeam.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Team name taken");
        }

        User currentUser = userService.getByUsernameOrThrow(currentUsername);
        if (currentUser.getTeam() != null && !currentUser.getTeam().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is already in a team");
        }

        currentUser = userService.updateUser(currentUsername, teamName, true, null);

        UserSession session = RedisSessionFilter.getSession(request);
        if (session != null) {
            session.setTeam(teamName);
            session.setTeamCaptain(true);
            RedisSessionFilter.setSession(request, session, sessionService);
        }

        return new MeOut(currentUser);
    }

    @Transactional
    public User joinTeam(HttpServletRequest request, String teamName, String currentUsername) {
        List<User> existingTeam = userRepository.findByTeam(teamName);
        if (existingTeam.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no such team");
        }

        User currentUser = userService.getByUsernameOrThrow(currentUsername);
        if (currentUser.getTeam() != null && !currentUser.getTeam().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is already in a team");
        }

        currentUser = userService.updateUser(currentUsername, teamName, false, null);

        UserSession session = RedisSessionFilter.getSession(request);
        if (session != null) {
            session.setTeam(teamName);
            session.setTeamCaptain(false);
            RedisSessionFilter.setSession(request, session, sessionService);
        }

        return currentUser;
    }

    @Transactional
    public void removeFromTeam(String teamName, String targetUsername, String actorUsername, Role actorRole, String actorTeam) {
        User target = userService.getByUsernameOrThrow(targetUsername);
        if (target.getTeam() == null || !teamName.equals(target.getTeam())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no such team");
        }

        if (actorRole != Role.SUPER_ADMIN && !teamName.equals(actorTeam)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden action");
        }

        boolean isSelf = targetUsername.equals(actorUsername);
        boolean isCaptain = Boolean.TRUE.equals(target.getTeamCaptain());

        if (!isSelf && actorRole != Role.SUPER_ADMIN && !Boolean.TRUE.equals(isCaptain)) {
            // Only captain or self or super_admin can kick
            User actor = userService.getByUsernameOrThrow(actorUsername);
            if (!Boolean.TRUE.equals(actor.getTeamCaptain())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only team captains can kick members");
            }
        }

        userService.updateUser(targetUsername, "", false, null);

        List<User> remaining = userRepository.findByTeam(teamName);
        if (!remaining.isEmpty()) {
            boolean hasCaptain = remaining.stream().anyMatch(u -> Boolean.TRUE.equals(u.getTeamCaptain()));
            if (!hasCaptain) {
                User newCaptain = remaining.get(0);
                userService.updateUser(newCaptain.getUsername(), teamName, true, null);
            }
        }
    }
}
