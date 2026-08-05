package com.privateer.scoreboard;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class UserTimeline {
    @JsonProperty("user_id")
    private Integer userId;
    private String username;
    private List<TimelineEntry> timeline;

    public UserTimeline() {}

    public UserTimeline(Integer userId, String username, List<TimelineEntry> timeline) {
        this.userId = userId;
        this.username = username;
        this.timeline = timeline;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public List<TimelineEntry> getTimeline() { return timeline; }
    public void setTimeline(List<TimelineEntry> timeline) { this.timeline = timeline; }

    public static class TimelineEntry {
        private String time;
        private int points;

        public TimelineEntry() {}

        public TimelineEntry(String time, int points) {
            this.time = time;
            this.points = points;
        }

        public String getTime() { return time; }
        public void setTime(String time) { this.time = time; }

        public int getPoints() { return points; }
        public void setPoints(int points) { this.points = points; }
    }
}
