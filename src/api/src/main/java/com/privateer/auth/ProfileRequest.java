package com.privateer.auth;

public class ProfileRequest {
    private String username;
    private String affiliation;

    public ProfileRequest() {}

    public ProfileRequest(String username, String affiliation) {
        this.username = username;
        this.affiliation = affiliation;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAffiliation() { return affiliation; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }
}
