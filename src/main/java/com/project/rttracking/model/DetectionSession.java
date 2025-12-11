package com.project.rttracking.model;

import java.time.LocalDateTime;

public class DetectionSession extends BaseEntity {

    private String sessionName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public DetectionSession(String sessionName) {
        super();
        this.sessionName = sessionName;
        this.startTime = LocalDateTime.now();
    }

    public String getSessionName() { return sessionName; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }

    public void endSession() {
        this.endTime = LocalDateTime.now();
    }
}
