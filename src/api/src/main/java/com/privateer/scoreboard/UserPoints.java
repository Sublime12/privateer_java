package com.privateer.scoreboard;

public class UserPoints {
    private String username;
    private int points;

    public UserPoints() {}

    public UserPoints(String username, int points) {
        this.username = username;
        this.points = points;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}
