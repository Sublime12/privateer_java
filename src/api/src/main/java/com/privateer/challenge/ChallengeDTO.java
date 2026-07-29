package com.privateer.challenge;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChallengeDTO {
    private Integer id;
    private String name;
    private String description;
    private Boolean visible;
    private List<String> tags = new ArrayList<>();
    private String flag;
    private Integer points;
    @JsonProperty("max_submissions")
    private Integer maxSubmissions;
    @JsonProperty("created_at")
    private String createdAt;
    @JsonProperty("updated_at")
    private String updatedAt;
    private List<ChallengeFileOutDTO> files = new ArrayList<>();

    public ChallengeDTO() {}

    public ChallengeDTO(Challenge c, boolean includeFlag) {
        this.id = c.getId();
        this.name = c.getName();
        this.description = c.getDescription();
        this.visible = c.getVisible();
        this.tags = c.getTags() != null ? c.getTags() : new ArrayList<>();
        this.flag = includeFlag ? c.getFlag() : null;
        this.points = c.getPoints();
        this.maxSubmissions = c.getMaxSubmissions();
        if (c.getCreatedAt() != null) {
            this.createdAt = c.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        if (c.getUpdatedAt() != null) {
            this.updatedAt = c.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        if (c.getFiles() != null) {
            this.files = c.getFiles().stream().map(ChallengeFileOutDTO::new).toList();
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getVisible() { return visible; }
    public void setVisible(Boolean visible) { this.visible = visible; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }

    public Integer getMaxSubmissions() { return maxSubmissions; }
    public void setMaxSubmissions(Integer maxSubmissions) { this.maxSubmissions = maxSubmissions; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public List<ChallengeFileOutDTO> getFiles() { return files; }
    public void setFiles(List<ChallengeFileOutDTO> files) { this.files = files; }
}
