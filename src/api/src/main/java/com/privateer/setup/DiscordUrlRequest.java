package com.privateer.setup;

public class DiscordUrlRequest {
    private String url;

    public DiscordUrlRequest() {}

    public DiscordUrlRequest(String url) {
        this.url = url;
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
