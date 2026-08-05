package com.privateer.scoreboard;

import com.privateer.submission.SubmissionService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/scoreboards")
public class ScoreboardController {

    private final SubmissionService submissionService;
    private final StringRedisTemplate redisTemplate;

    public ScoreboardController(SubmissionService submissionService, StringRedisTemplate redisTemplate) {
        this.submissionService = submissionService;
        this.redisTemplate = redisTemplate;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<List<UserWithPoints>> listScoreboard(
            @RequestParam(name = "top", required = false) Integer top) {
        List<UserWithPoints> list = submissionService.getUsersWithPoints();
        if (top != null && top > 0 && top < list.size()) {
            list = list.subList(0, top);
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/timeline")
    public ResponseEntity<List<UserTimeline>> getAllUsersTimeline() {
        return ResponseEntity.ok(submissionService.getAllUsersScoreTimelines());
    }

    @PostMapping("/summary")
    public ResponseEntity<ScoreboardSummary> getOrGenerateSummary() {
        String cached = redisTemplate.opsForValue().get("scoreboard-summary");
        if (cached != null && !cached.isBlank()) {
            return ResponseEntity.ok(new ScoreboardSummary(cached));
        }

        List<UserWithPoints> users = submissionService.getUsersWithPoints();
        String summaryText;
        if (users.isEmpty()) {
            summaryText = "No summary could be made.";
        } else {
            UserWithPoints top = users.get(0);
            summaryText = String.format("Top user: %s (%d points). Total active participants: %d.",
                    top.getUsername(), top.getTotalPoints(), users.size());
        }

        redisTemplate.opsForValue().set("scoreboard-summary", summaryText, 2, TimeUnit.MINUTES);
        return ResponseEntity.ok(new ScoreboardSummary(summaryText));
    }
}
