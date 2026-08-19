package com.privateer.orchestration;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orchestration_builds")
public class Build {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "challenge_id", nullable = false)
    private Integer challengeId;

    @Column(name = "image_name", nullable = false, length = 255)
    private String imageName;

    @Column(name = "image_tag", nullable = false, length = 100)
    private String imageTag;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Build() {}

    public Build(Integer challengeId, String imageName, String imageTag) {
        this.challengeId = challengeId;
        this.imageName = imageName;
        this.imageTag = imageTag;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getChallengeId() { return challengeId; }
    public void setChallengeId(Integer challengeId) { this.challengeId = challengeId; }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public String getImageTag() { return imageTag; }
    public void setImageTag(String imageTag) { this.imageTag = imageTag; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
