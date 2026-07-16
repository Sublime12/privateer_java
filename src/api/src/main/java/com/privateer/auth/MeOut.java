package com.privateer.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MeOut {
    private String username;
    private Boolean administrator;
    private String affiliation;
    private String team;
    @JsonProperty("team_captain")
    private Boolean teamCaptain;

    public MeOut() {}

    public MeOut(User user) {
        this.username = user.getUsername();
        this.administrator = user.getAdministrator();
        this.affiliation = user.getAffiliation();
        this.team = user.getTeam();
        this.teamCaptain = user.getTeamCaptain();
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Boolean getAdministrator() { return administrator; }
    public void setAdministrator(Boolean administrator) { this.administrator = administrator; }

    public String getAffiliation() { return affiliation; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }

    public Boolean getTeamCaptain() { return teamCaptain; }
    public void setTeamCaptain(Boolean teamCaptain) { this.teamCaptain = teamCaptain; }
}
