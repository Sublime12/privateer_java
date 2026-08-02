package com.privateer.submission;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "challenge_id", nullable = false)
    private Integer challengeId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(columnDefinition = "TEXT")
    private String flag = "";

    @Column(name = "has_succeeded", nullable = false)
    private Boolean hasSucceeded = false;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    public Submission() {}

    public Submission(Integer challengeId, Integer userId, String flag, Boolean hasSucceeded) {
        this.challengeId = challengeId;
        this.userId = userId;
        this.flag = flag;
        this.hasSucceeded = hasSucceeded != null && hasSucceeded;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getChallengeId() { return challengeId; }
    public void setChallengeId(Integer challengeId) { this.challengeId = challengeId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }

    public Boolean getHasSucceeded() { return hasSucceeded; }
    public void setHasSucceeded(Boolean hasSucceeded) { this.hasSucceeded = hasSucceeded; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}
