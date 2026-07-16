package com.privateer.auth;

public class UserOut {
    private String username;
    private Boolean administrator;

    public UserOut() {}

    public UserOut(User u) {
        this.username = u.getUsername();
        this.administrator = u.getAdministrator();
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Boolean getAdministrator() { return administrator; }
    public void setAdministrator(Boolean administrator) { this.administrator = administrator; }
}
