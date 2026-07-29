package com.privateer.challenge;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ChallengeFileOutDTO {
    private Integer id;
    @JsonProperty("original_name")
    private String originalName;
    @JsonProperty("content_type")
    private String contentType;

    public ChallengeFileOutDTO() {}

    public ChallengeFileOutDTO(ChallengeFile file) {
        this.id = file.getId();
        this.originalName = file.getOriginalName();
        this.contentType = file.getContentType();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
}
