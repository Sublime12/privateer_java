package com.privateer.team;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TeamMemberDTO {
    private String username;

    @JsonProperty("team_captain")
    @JsonAlias("is_captain")
    private Boolean teamCaptain;

    public TeamMemberDTO() {}

    public TeamMemberDTO(String username, Boolean isCaptain) {
        this.username = username;
        this.teamCaptain = isCaptain != null && isCaptain;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @JsonProperty("team_captain")
    public Boolean getTeamCaptain() { return teamCaptain; }
    public void setTeamCaptain(Boolean teamCaptain) { this.teamCaptain = teamCaptain; }

    @JsonProperty("is_captain")
    public Boolean getIsCaptain() { return teamCaptain; }
}
