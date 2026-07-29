package com.privateer.challenge;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ChallengeCreateDTO {
    private String name;
    private String description;
    private Boolean visible;
    private List<String> tags;
    private String flag;
    private Integer points;
    @JsonProperty("max_submissions")
    private Integer maxSubmissions;

    public ChallengeCreateDTO() {}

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
}
