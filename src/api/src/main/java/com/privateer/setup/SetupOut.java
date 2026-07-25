package com.privateer.setup;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public class SetupOut {
    private Map<String, String> settings;
    @JsonProperty("is_setup")
    private Boolean isSetup;

    public SetupOut() {}

    public SetupOut(Map<String, String> settings, Boolean isSetup) {
        this.settings = settings;
        this.isSetup = isSetup;
    }

    public Map<String, String> getSettings() { return settings; }
    public void setSettings(Map<String, String> settings) { this.settings = settings; }

    public Boolean getIsSetup() { return isSetup; }
    public void setIsSetup(Boolean isSetup) { this.isSetup = isSetup; }
}
