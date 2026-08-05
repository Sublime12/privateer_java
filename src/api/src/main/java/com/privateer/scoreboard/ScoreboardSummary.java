package com.privateer.scoreboard;

public class ScoreboardSummary {
    private String summary;

    public ScoreboardSummary() {}

    public ScoreboardSummary(String summary) {
        this.summary = summary;
    }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
