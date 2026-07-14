package com.privateer.security;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserSession implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("uid")
    private Integer uid;

    @JsonProperty("username")
    private String username;

    @JsonProperty("affiliation")
    private String affiliation = "";

    @JsonProperty("administrator")
    private Boolean administrator = false;

    @JsonProperty("team")
    private String team;

    @JsonProperty("team_captain")
    private Boolean teamCaptain = false;

    public UserSession() {}

    public UserSession(Integer uid, String username, String affiliation, Boolean administrator, String team, Boolean teamCaptain) {
        this.uid = uid;
        this.username = username;
        this.affiliation = affiliation != null ? affiliation : "";
        this.administrator = administrator != null && administrator;
        this.team = team;
        this.teamCaptain = teamCaptain != null && teamCaptain;
    }

    public Integer getUid() { return uid; }
    public void setUid(Integer uid) { this.uid = uid; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAffiliation() { return affiliation != null ? affiliation : ""; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }

    public Boolean getAdministrator() { return administrator != null && administrator; }
    public void setAdministrator(Boolean administrator) { this.administrator = administrator; }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }

    public Boolean getTeamCaptain() { return teamCaptain != null && teamCaptain; }
    public void setTeamCaptain(Boolean teamCaptain) { this.teamCaptain = teamCaptain; }
}
