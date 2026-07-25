package com.privateer.setup;

public class SetupRequest {
    private String name;
    private String description;
    private String slogan;
    private String mode;
    private String username;
    private String password;

    public SetupRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSlogan() { return slogan; }
    public void setSlogan(String slogan) { this.slogan = slogan; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
