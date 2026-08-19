package com.privateer.orchestration;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orchestration_instances")
public class Instance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "challenge_id", nullable = false)
    private Integer challengeId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "container_id", nullable = false, length = 128)
    private String containerId;

    @Column(name = "hostname_fqdn", nullable = false, length = 255)
    private String hostnameFqdn;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Instance() {}

    public Instance(Integer challengeId, Integer userId, String containerId, String hostnameFqdn) {
        this.challengeId = challengeId;
        this.userId = userId;
        this.containerId = containerId;
        this.hostnameFqdn = hostnameFqdn;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getChallengeId() { return challengeId; }
    public void setChallengeId(Integer challengeId) { this.challengeId = challengeId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getContainerId() { return containerId; }
    public void setContainerId(String containerId) { this.containerId = containerId; }

    public String getHostnameFqdn() { return hostnameFqdn; }
    public void setHostnameFqdn(String hostnameFqdn) { this.hostnameFqdn = hostnameFqdn; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
