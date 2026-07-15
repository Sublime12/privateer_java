package com.privateer.auth;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false)
    private Boolean administrator = false;

    @Column(nullable = false)
    private String affiliation = "";

    @Column(length = 50)
    private String team;

    @Column(name = "team_captain", nullable = false)
    private Boolean teamCaptain = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public User() {}

    public User(String username, String passwordHash, Boolean administrator) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.administrator = administrator != null ? administrator : false;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Boolean getAdministrator() { return administrator != null && administrator; }
    public void setAdministrator(Boolean administrator) { this.administrator = administrator; }

    public String getAffiliation() { return affiliation != null ? affiliation : ""; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }

    public Boolean getTeamCaptain() { return teamCaptain != null && teamCaptain; }
    public void setTeamCaptain(Boolean teamCaptain) { this.teamCaptain = teamCaptain; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
