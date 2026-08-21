package com.privateer.orchestration;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OrchestrationSummaryDTO {
    @JsonProperty("challenge_id")
    private Integer challengeId;

    @JsonProperty("instance_id")
    private Integer instanceId;

    @JsonProperty("hostname_fqdn")
    private String hostnameFqdn;

    public OrchestrationSummaryDTO() {}

    public OrchestrationSummaryDTO(Integer challengeId, Integer instanceId, String hostnameFqdn) {
        this.challengeId = challengeId;
        this.instanceId = instanceId;
        this.hostnameFqdn = hostnameFqdn;
    }

    public Integer getChallengeId() { return challengeId; }
    public void setChallengeId(Integer challengeId) { this.challengeId = challengeId; }

    public Integer getInstanceId() { return instanceId; }
    public void setInstanceId(Integer instanceId) { this.instanceId = instanceId; }

    public String getHostnameFqdn() { return hostnameFqdn; }
    public void setHostnameFqdn(String hostnameFqdn) { this.hostnameFqdn = hostnameFqdn; }
}
