package com.privateer.submission;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.format.DateTimeFormatter;

public class SubmissionStatus {
    private Integer id;
    @JsonProperty("challenge_id")
    private Integer challengeId;
    @JsonProperty("user_id")
    private Integer userId;
    private String flag;
    @JsonProperty("has_succeeded")
    private Boolean hasSucceeded;
    @JsonProperty("is_valid")
    private Boolean isValid;
    @JsonProperty("submitted_at")
    private String submittedAt;
    @JsonProperty("tries_used")
    private Integer triesUsed;
    @JsonProperty("max_submissions")
    private Integer maxSubmissions;

    public SubmissionStatus() {}

    public SubmissionStatus(Submission submission, int triesUsed, Integer maxSubmissions) {
        this.id = submission.getId();
        this.challengeId = submission.getChallengeId();
        this.userId = submission.getUserId();
        this.flag = submission.getFlag();
        this.hasSucceeded = submission.getHasSucceeded();
        this.isValid = submission.getHasSucceeded();
        if (submission.getSubmittedAt() != null) {
            this.submittedAt = submission.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        this.triesUsed = triesUsed;
        this.maxSubmissions = maxSubmissions != null ? maxSubmissions : 0;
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

    public Boolean getIsValid() { return isValid; }
    public void setIsValid(Boolean isValid) { this.isValid = isValid; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }

    public Integer getTriesUsed() { return triesUsed; }
    public void setTriesUsed(Integer triesUsed) { this.triesUsed = triesUsed; }

    public Integer getMaxSubmissions() { return maxSubmissions; }
    public void setMaxSubmissions(Integer maxSubmissions) { this.maxSubmissions = maxSubmissions; }
}
