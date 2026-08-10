package com.privateer.team;

import com.privateer.auth.MeOut;
import com.privateer.auth.User;
import com.privateer.auth.UserService;
import com.privateer.security.AclEnums.Role;
import com.privateer.security.RedisSessionFilter;
import com.privateer.security.SecurityUtils;
import com.privateer.security.UserSession;
import com.privateer.setting.Setting;
import com.privateer.setting.SettingRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/teams")
public class TeamController {

    private final TeamService teamService;
    private final UserService userService;
    private final SecurityUtils securityUtils;
    private final SettingRepository settingRepository;

    public TeamController(TeamService teamService, UserService userService, SecurityUtils securityUtils, SettingRepository settingRepository) {
        this.teamService = teamService;
        this.userService = userService;
        this.securityUtils = securityUtils;
        this.settingRepository = settingRepository;
    }

    private void checkTeamsEnabled() {
        Setting modeSetting = settingRepository.findByKey("mode").orElse(null);
        if (modeSetting == null || !"team".equals(modeSetting.getValue())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Teams are disabled");
        }
    }

    @GetMapping({"", "/"})
    public ResponseEntity<List<TeamDTO>> listTeams() {
        checkTeamsEnabled();
        return ResponseEntity.ok(teamService.listTeams());
    }

    @PostMapping({"", "/"})
    public ResponseEntity<MeOut> createTeam(HttpServletRequest request, @RequestBody TeamCreateDTO payload) {
        checkTeamsEnabled();
        UserSession session = securityUtils.requireSession(request);
        MeOut me = teamService.createTeam(request, payload.getTeam(), session.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(me);
    }

    @GetMapping("/{team_name}")
    public ResponseEntity<List<TeamMemberDTO>> teamMembers(HttpServletRequest request, @PathVariable("team_name") String teamName) {
        checkTeamsEnabled();
        UserSession session = securityUtils.requireSession(request);
        Role role = securityUtils.getUserRole(request);

        User currentUser = userService.getByUsernameOrThrow(session.getUsername());
        if (role != Role.SUPER_ADMIN && !teamName.equals(currentUser.getTeam())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no such team");
        }
        return ResponseEntity.ok(teamService.getMembers(teamName));
    }

    @PutMapping("/{team_name}")
    public ResponseEntity<User> joinTeam(HttpServletRequest request, @PathVariable("team_name") String teamName) {
        checkTeamsEnabled();
        UserSession session = securityUtils.requireSession(request);
        User user = teamService.joinTeam(request, teamName, session.getUsername());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{team_name}/leave")
    public ResponseEntity<Void> leaveTeam(HttpServletRequest request, @PathVariable("team_name") String teamName) {
        checkTeamsEnabled();
        UserSession session = securityUtils.requireSession(request);
        Role role = securityUtils.getUserRole(request);

        teamService.removeFromTeam(teamName, session.getUsername(), session.getUsername(), role, session.getTeam());
        session.setTeam(null);
        session.setTeamCaptain(false);
        RedisSessionFilter.setSession(request, session, null);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{team_name}/kick/{kicked_user}")
    public ResponseEntity<Void> kickFromTeam(
            HttpServletRequest request,
            @PathVariable("team_name") String teamName,
            @PathVariable("kicked_user") String kickedUser) {
        checkTeamsEnabled();
        UserSession session = securityUtils.requireSession(request);
        Role role = securityUtils.getUserRole(request);

        teamService.removeFromTeam(teamName, kickedUser, session.getUsername(), role, session.getTeam());
        return ResponseEntity.noContent().build();
    }
}
