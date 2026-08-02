package com.privateer.submission;

public class SubmissionRequest {
    private String flag;

    public SubmissionRequest() {}

    public SubmissionRequest(String flag) {
        this.flag = flag;
    }

    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }
}
