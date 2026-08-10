package com.privateer.team;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TeamDTO {
    private String name;
    @JsonProperty("member_count")
    private Long memberCount;

    public TeamDTO() {}

    public TeamDTO(String name, Long memberCount) {
        this.name = name;
        this.memberCount = memberCount;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getMemberCount() { return memberCount; }
    public void setMemberCount(Long memberCount) { this.memberCount = memberCount; }
}
