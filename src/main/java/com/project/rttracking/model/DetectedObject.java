package com.project.rttracking.model;

import java.time.LocalDateTime;

public class DetectedObject extends BaseEntity {

    private Long sessionId;
    private String objectLabel;
    private double confidence;
    private int x, y, width, height;
    private LocalDateTime detectedAt;

    public DetectedObject(Long sessionId, String objectLabel, double confidence,
                          int x, int y, int width, int height) {
        super();
        this.sessionId = sessionId;
        this.objectLabel = objectLabel;
        this.confidence = confidence;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.detectedAt = LocalDateTime.now();
    }

    public Long getSessionId() { return sessionId; }
    public String getObjectLabel() { return objectLabel; }
    public double getConfidence() { return confidence; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public LocalDateTime getDetectedAt() { return detectedAt; }
}
