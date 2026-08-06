package com.privateer.summary;

import com.privateer.security.SecurityUtils;
import com.privateer.security.UserSession;
import com.privateer.setting.Setting;
import com.privateer.setting.SettingRepository;
import com.privateer.submission.SubmissionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class SummaryController {

    private final SubmissionService submissionService;
    private final SecurityUtils securityUtils;
    private final SettingRepository settingRepository;

    public SummaryController(SubmissionService submissionService, SecurityUtils securityUtils, SettingRepository settingRepository) {
        this.submissionService = submissionService;
        this.securityUtils = securityUtils;
        this.settingRepository = settingRepository;
    }

    @GetMapping("/profile")
    public ResponseEntity<SummaryDTO> getMyProfile(HttpServletRequest request) {
        Integer userId = securityUtils.requireUserId(request);

        Map<String, Integer> totals = submissionService.getUserAttemptTotals(userId);
        List<Map<String, Object>> data = new ArrayList<>();
        data.add(Map.of("name", "Fail", "total", totals.getOrDefault("fail", 0)));
        data.add(Map.of("name", "Solve", "total", totals.getOrDefault("solve", 0)));

        List<Map<String, Object>> solves = submissionService.getUserSolves(userId);
        int totalPoints = submissionService.getUserTotalPoints(userId);
        Integer rank = submissionService.getUserRank(userId);
        List<Map<String, Object>> history = submissionService.getUserScoreTimeline(userId);

        SummaryDTO dto = new SummaryDTO();
        dto.setData(data);
        dto.setSolves(solves);
        dto.setPoints(totalPoints);
        dto.setRank(rank);
        dto.setHistory(history);

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/team_profile")
    public ResponseEntity<SummaryDTO> getTeamProfile(HttpServletRequest request) {
        UserSession session = securityUtils.requireSession(request);
        String teamName = session.getTeam();
        if (teamName == null || teamName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not in a team");
        }

        Setting modeSetting = settingRepository.findByKey("mode").orElse(null);
        if (modeSetting == null || !"team".equals(modeSetting.getValue())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Teams are disabled");
        }

        Map<String, Integer> totals = submissionService.getTeamAttemptTotals(teamName);
        List<Map<String, Object>> data = new ArrayList<>();
        data.add(Map.of("name", "Fail", "total", totals.getOrDefault("fail", 0)));
        data.add(Map.of("name", "Solve", "total", totals.getOrDefault("solve", 0)));

        List<Map<String, Object>> solves = submissionService.getTeamSolves(teamName);
        int totalPoints = submissionService.getTeamTotalPoints(teamName);
        Integer rank = submissionService.getTeamRank(teamName);
        List<Map<String, Object>> history = submissionService.getTeamScoreTimeline(teamName);

        SummaryDTO dto = new SummaryDTO();
        dto.setData(data);
        dto.setSolves(solves);
        dto.setPoints(totalPoints);
        dto.setRank(rank);
        dto.setHistory(history);

        return ResponseEntity.ok(dto);
    }
}
