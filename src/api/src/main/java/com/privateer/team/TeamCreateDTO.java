package com.privateer.team;

public class TeamCreateDTO {
    private String team;

    public TeamCreateDTO() {}

    public TeamCreateDTO(String team) {
        this.team = team;
    }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }
}
