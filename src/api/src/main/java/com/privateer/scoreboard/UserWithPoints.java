package com.privateer.scoreboard;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserWithPoints {
    private Integer id;
    private String username;
    private String affiliation;
    private String team;
    @JsonProperty("total_points")
    private int totalPoints;

    public UserWithPoints() {}

    public UserWithPoints(Integer id, String username, String affiliation, String team, int totalPoints) {
        this.id = id;
        this.username = username;
        this.affiliation = affiliation != null ? affiliation : "";
        this.team = team;
        this.totalPoints = totalPoints;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAffiliation() { return affiliation; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
}
