package com.privateer.orchestration;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orchestration_configurations")
public class Orchestration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "challenge_id", nullable = false, unique = true)
    private Integer challengeId;

    @Column(name = "internal_port", nullable = false)
    private Integer internalPort;

    @Column(name = "hostname_base", nullable = false, length = 100)
    private String hostnameBase;

    @Column(nullable = false, length = 20)
    private String mode = "per_user";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Orchestration() {}

    public Orchestration(Integer challengeId, Integer internalPort, String hostnameBase, String mode) {
        this.challengeId = challengeId;
        this.internalPort = internalPort;
        this.hostnameBase = hostnameBase;
        this.mode = mode != null ? mode : "per_user";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getChallengeId() { return challengeId; }
    public void setChallengeId(Integer challengeId) { this.challengeId = challengeId; }

    public Integer getInternalPort() { return internalPort; }
    public void setInternalPort(Integer internalPort) { this.internalPort = internalPort; }

    public String getHostnameBase() { return hostnameBase; }
    public void setHostnameBase(String hostnameBase) { this.hostnameBase = hostnameBase; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
