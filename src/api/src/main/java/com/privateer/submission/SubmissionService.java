package com.privateer.submission;

import com.privateer.auth.User;
import com.privateer.auth.UserRepository;
import com.privateer.challenge.Challenge;
import com.privateer.challenge.ChallengeRepository;
import com.privateer.discord.DiscordMessage;
import com.privateer.discord.DiscordMessageRepository;
import com.privateer.discord.DiscordService;
import com.privateer.scoreboard.UserTimeline;
import com.privateer.scoreboard.UserWithPoints;
import com.privateer.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SubmissionService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);

    private final SubmissionRepository submissionRepository;
    private final ChallengeRepository challengeRepository;
    private final UserRepository userRepository;
    private final DiscordMessageRepository discordMessageRepository;
    private final DiscordService discordService;
    private final NotificationWebSocketHandler webSocketHandler;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ChallengeRepository challengeRepository,
            UserRepository userRepository,
            DiscordMessageRepository discordMessageRepository,
            DiscordService discordService,
            NotificationWebSocketHandler webSocketHandler) {
        this.submissionRepository = submissionRepository;
        this.challengeRepository = challengeRepository;
        this.userRepository = userRepository;
        this.discordMessageRepository = discordMessageRepository;
        this.discordService = discordService;
        this.webSocketHandler = webSocketHandler;
    }

    public SubmissionStatus getLatestWithLimits(Integer challengeId, Integer userId) {
        Optional<Submission> latestOpt = submissionRepository.findTopByUserIdAndChallengeIdOrderBySubmittedAtDesc(userId, challengeId);
        if (latestOpt.isEmpty()) {
            return null;
        }

        Submission latest = latestOpt.get();
        int tries = submissionRepository.countByUserIdAndChallengeId(userId, challengeId);
        Optional<Challenge> chalOpt = challengeRepository.findById(challengeId);
        Integer maxSubs = chalOpt.map(Challenge::getMaxSubmissions).orElse(0);

        return new SubmissionStatus(latest, tries, maxSubs);
    }

    @Transactional
    public SubmissionStatus checkAndSubmitFlag(Integer challengeId, Integer userId, String flag, String username) {
        SubmissionStatus existing = getLatestWithLimits(challengeId, userId);
        if (existing != null && Boolean.TRUE.equals(existing.getIsValid())) {
            return existing;
        }

        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Challenge not found"));

        int maxSubs = challenge.getMaxSubmissions() != null ? challenge.getMaxSubmissions() : 0;
        if (maxSubs > 0) {
            int attempts = submissionRepository.countByUserIdAndChallengeId(userId, challengeId);
            if (attempts >= maxSubs) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Max submissions reached");
            }
        }

        boolean hasSucceeded = flag.equals(challenge.getFlag());

        Submission submission = new Submission(challengeId, userId, flag, hasSucceeded);
        submission = submissionRepository.save(submission);

        // Gather user info
        User userObj = userRepository.findById(userId).orElse(null);
        String usernameToUse = username != null ? username : (userObj != null ? userObj.getUsername() : "anonyme");
        String teamName = userObj != null ? userObj.getTeam() : null;

        // Broadcast notification event
        Map<String, Object> payload = new HashMap<>();
        payload.put("challenge_id", challengeId);
        payload.put("user_id", userId);
        payload.put("username", usernameToUse);
        payload.put("challenge_name", challenge.getName());
        if (teamName != null) payload.put("team", teamName);

        if (hasSucceeded) {
            payload.put("type", "solve");
        } else {
            payload.put("type", "attempt");
            payload.put("flag_attempt", flag);
        }

        try {
            webSocketHandler.broadcast(payload);
        } catch (Exception e) {
            log.warn("Failed to broadcast submission websocket event: {}", e.getMessage());
        }

        SubmissionStatus status = getLatestWithLimits(challengeId, userId);

        // If solved, handle announcements
        if (hasSucceeded) {
            int solveNumber = submissionRepository.countSolvesByChallengeId(challengeId);
            String displayName = teamName != null ? usernameToUse + " (" + teamName + ")" : usernameToUse;

            String content;
            if (solveNumber == 1) {
                content = ":drop_of_blood: Bravo à " + displayName + " pour le first blood de " + challenge.getName() + " :drop_of_blood:";
            } else {
                content = "Bravo à " + displayName + " pour le " + solveNumber + "e solve de " + challenge.getName();
            }

            DiscordMessage message = new DiscordMessage(content);
            discordMessageRepository.save(message);

            discordService.sendDiscordMessage(content);
        }

        return status;
    }

    public List<UserWithPoints> getUsersWithPoints() {
        List<User> users = userRepository.findAll();
        List<UserWithPoints> result = new ArrayList<>();

        for (User u : users) {
            int points = getUserTotalPoints(u.getId());
            result.add(new UserWithPoints(u.getId(), u.getUsername(), u.getAffiliation(), u.getTeam(), points));
        }

        result.sort((a, b) -> Integer.compare(b.getTotalPoints(), a.getTotalPoints()));
        return result;
    }

    public List<UserTimeline> getAllUsersScoreTimelines() {
        List<User> users = userRepository.findAll();
        List<UserTimeline> result = new ArrayList<>();

        for (User u : users) {
            List<UserTimeline.TimelineEntry> entries = getUserScoreTimelineEntries(u.getId());
            if (!entries.isEmpty()) {
                result.add(new UserTimeline(u.getId(), u.getUsername(), entries));
            }
        }
        result.sort(Comparator.comparingInt(UserTimeline::getUserId));
        return result;
    }

    public Map<String, Integer> getUserAttemptTotals(Integer userId) {
        List<Object[]> rows = submissionRepository.countUserAttemptsGroupBySuccess(userId);
        int solves = 0;
        int fails = 0;

        for (Object[] row : rows) {
            Boolean success = (Boolean) row[0];
            Long count = (Long) row[1];
            if (Boolean.TRUE.equals(success)) {
                solves = count.intValue();
            } else {
                fails = count.intValue();
            }
        }

        Map<String, Integer> res = new HashMap<>();
        res.put("solve", solves);
        res.put("fail", fails);
        return res;
    }

    public List<Map<String, Object>> getUserSolves(Integer userId) {
        List<Submission> solves = submissionRepository.findByUserIdAndHasSucceededTrue(userId);
        Map<Integer, Submission> firstSolves = new LinkedHashMap<>();

        for (Submission s : solves) {
            firstSolves.putIfAbsent(s.getChallengeId(), s);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Submission s : firstSolves.values()) {
            Optional<Challenge> cOpt = challengeRepository.findById(s.getChallengeId());
            if (cOpt.isPresent()) {
                Challenge c = cOpt.get();
                Map<String, Object> map = new HashMap<>();
                map.put("id", c.getId());
                map.put("challenge", c.getName());
                map.put("points", c.getPoints());
                map.put("time", s.getSubmittedAt() != null ? s.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
                result.add(map);
            }
        }
        return result;
    }

    public int getUserTotalPoints(Integer userId) {
        List<Submission> solves = submissionRepository.findByUserIdAndHasSucceededTrue(userId);
        Set<Integer> solvedChalIds = new HashSet<>();
        for (Submission s : solves) {
            solvedChalIds.add(s.getChallengeId());
        }

        int total = 0;
        for (Integer cid : solvedChalIds) {
            Optional<Challenge> cOpt = challengeRepository.findById(cid);
            if (cOpt.isPresent()) {
                total += cOpt.get().getPoints();
            }
        }
        return total;
    }

    public Integer getUserRank(Integer userId) {
        List<UserWithPoints> ranked = getUsersWithPoints();
        for (int i = 0; i < ranked.size(); i++) {
            if (ranked.get(i).getId().equals(userId)) {
                return i + 1;
            }
        }
        return null;
    }

    public List<Map<String, Object>> getUserScoreTimeline(Integer userId) {
        List<UserTimeline.TimelineEntry> entries = getUserScoreTimelineEntries(userId);
        List<Map<String, Object>> res = new ArrayList<>();
        for (UserTimeline.TimelineEntry e : entries) {
            Map<String, Object> m = new HashMap<>();
            m.put("time", e.getTime());
            m.put("points", e.getPoints());
            res.add(m);
        }
        return res;
    }

    private List<UserTimeline.TimelineEntry> getUserScoreTimelineEntries(Integer userId) {
        List<Submission> solves = submissionRepository.findByUserIdOrderBySubmittedAtAsc(userId);
        Set<Integer> seen = new HashSet<>();
        List<UserTimeline.TimelineEntry> entries = new ArrayList<>();

        int runningTotal = 0;
        for (Submission s : solves) {
            if (Boolean.TRUE.equals(s.getHasSucceeded()) && seen.add(s.getChallengeId())) {
                Optional<Challenge> cOpt = challengeRepository.findById(s.getChallengeId());
                if (cOpt.isPresent()) {
                    runningTotal += cOpt.get().getPoints();
                    String timeStr = s.getSubmittedAt() != null ? s.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "";
                    entries.add(new UserTimeline.TimelineEntry(timeStr, runningTotal));
                }
            }
        }
        return entries;
    }

    public Map<String, Integer> getTeamAttemptTotals(String teamName) {
        int solves = submissionRepository.countTeamDistinctSolves(teamName);
        int fails = submissionRepository.countTeamFails(teamName);
        Map<String, Integer> map = new HashMap<>();
        map.put("solve", solves);
        map.put("fail", fails);
        return map;
    }

    public List<Map<String, Object>> getTeamSolves(String teamName) {
        List<User> members = userRepository.findByTeam(teamName);
        Map<Integer, Submission> firstSolves = new LinkedHashMap<>();

        for (User m : members) {
            List<Submission> solves = submissionRepository.findByUserIdAndHasSucceededTrue(m.getId());
            for (Submission s : solves) {
                firstSolves.putIfAbsent(s.getChallengeId(), s);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Submission s : firstSolves.values()) {
            Optional<Challenge> cOpt = challengeRepository.findById(s.getChallengeId());
            if (cOpt.isPresent()) {
                Challenge c = cOpt.get();
                Map<String, Object> map = new HashMap<>();
                map.put("id", c.getId());
                map.put("challenge", c.getName());
                map.put("points", c.getPoints());
                map.put("time", s.getSubmittedAt() != null ? s.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
                result.add(map);
            }
        }
        return result;
    }

    public int getTeamTotalPoints(String teamName) {
        List<User> members = userRepository.findByTeam(teamName);
        Set<Integer> solvedChalIds = new HashSet<>();

        for (User m : members) {
            List<Submission> solves = submissionRepository.findByUserIdAndHasSucceededTrue(m.getId());
            for (Submission s : solves) {
                solvedChalIds.add(s.getChallengeId());
            }
        }

        int total = 0;
        for (Integer cid : solvedChalIds) {
            Optional<Challenge> cOpt = challengeRepository.findById(cid);
            if (cOpt.isPresent()) {
                total += cOpt.get().getPoints();
            }
        }
        return total;
    }

    public Integer getTeamRank(String teamName) {
        List<User> users = userRepository.findAll();
        Set<String> teams = new HashSet<>();
        for (User u : users) {
            if (u.getTeam() != null && !u.getTeam().isBlank()) {
                teams.add(u.getTeam());
            }
        }

        List<Map.Entry<String, Integer>> rankedTeams = new ArrayList<>();
        for (String t : teams) {
            rankedTeams.add(new AbstractMap.SimpleEntry<>(t, getTeamTotalPoints(t)));
        }
        rankedTeams.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        for (int i = 0; i < rankedTeams.size(); i++) {
            if (rankedTeams.get(i).getKey().equals(teamName)) {
                return i + 1;
            }
        }
        return null;
    }

    public List<Map<String, Object>> getTeamScoreTimeline(String teamName) {
        List<User> members = userRepository.findByTeam(teamName);
        List<Submission> allSolves = new ArrayList<>();

        for (User m : members) {
            allSolves.addAll(submissionRepository.findByUserIdOrderBySubmittedAtAsc(m.getId()));
        }
        allSolves.sort(Comparator.comparing(Submission::getSubmittedAt));

        Set<Integer> seen = new HashSet<>();
        List<Map<String, Object>> timeline = new ArrayList<>();
        int runningTotal = 0;

        for (Submission s : allSolves) {
            if (Boolean.TRUE.equals(s.getHasSucceeded()) && seen.add(s.getChallengeId())) {
                Optional<Challenge> cOpt = challengeRepository.findById(s.getChallengeId());
                if (cOpt.isPresent()) {
                    runningTotal += cOpt.get().getPoints();
                    Map<String, Object> m = new HashMap<>();
                    m.put("time", s.getSubmittedAt() != null ? s.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "");
                    m.put("points", runningTotal);
                    timeline.add(m);
                }
            }
        }
        return timeline;
    }
}
