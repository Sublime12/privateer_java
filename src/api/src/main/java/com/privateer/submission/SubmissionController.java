package com.privateer.submission;

import com.privateer.security.SecurityUtils;
import com.privateer.security.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final SecurityUtils securityUtils;

    public SubmissionController(SubmissionService submissionService, SecurityUtils securityUtils) {
        this.submissionService = submissionService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/{challenge_id}")
    public ResponseEntity<SubmissionStatus> getChallengeStatus(
            HttpServletRequest request,
            @PathVariable("challenge_id") Integer challengeId) {
        Integer userId = securityUtils.requireUserId(request);
        SubmissionStatus status = submissionService.getLatestWithLimits(challengeId, userId);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/{challenge_id}")
    public ResponseEntity<SubmissionStatus> checkFlagSubmission(
            HttpServletRequest request,
            @PathVariable("challenge_id") Integer challengeId,
            @RequestBody SubmissionRequest body) {
        UserSession session = securityUtils.requireSession(request);
        Integer userId = session.getUid();
        String username = session.getUsername() != null ? session.getUsername() : "anonyme";

        SubmissionStatus status = submissionService.checkAndSubmitFlag(challengeId, userId, body.getFlag(), username);
        return ResponseEntity.ok(status);
    }
}
