package com.privateer.orchestration;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OrchestrationDashboardDTO {
    @JsonProperty("active_containers_count")
    private long activeContainersCount;

    @JsonProperty("active_challenges_count")
    private long activeChallengesCount;

    public OrchestrationDashboardDTO() {}

    public OrchestrationDashboardDTO(long activeContainersCount, long activeChallengesCount) {
        this.activeContainersCount = activeContainersCount;
        this.activeChallengesCount = activeChallengesCount;
    }

    public long getActiveContainersCount() { return activeContainersCount; }
    public void setActiveContainersCount(long activeContainersCount) { this.activeContainersCount = activeContainersCount; }

    public long getActiveChallengesCount() { return activeChallengesCount; }
    public void setActiveChallengesCount(long activeChallengesCount) { this.activeChallengesCount = activeChallengesCount; }
}
