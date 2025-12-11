package com.project.rttracking.threads;

import com.project.rttracking.dao.DetectedObjectDAO;
import com.project.rttracking.detection.Detector;
import com.project.rttracking.model.DetectedObject;

import java.sql.SQLException;
import java.util.List;

public class DetectionTask implements Runnable {

    private final Long sessionId;
    private final Detector detector;
    private final DetectedObjectDAO detectedObjectDAO;
    private volatile boolean running = true;

    public DetectionTask(Long sessionId, Detector detector, DetectedObjectDAO detectedObjectDAO) {
        this.sessionId = sessionId;
        this.detector = detector;
        this.detectedObjectDAO = detectedObjectDAO;
    }

    @Override
    public void run() {
        System.out.println("Detection thread started...");

        while (running) {
            try {
                List<DetectedObject> objs = detector.detectObjects(sessionId);
                for (DetectedObject obj : objs) {
                    detectedObjectDAO.save(obj);
                    System.out.println("Saved: " + obj.getObjectLabel());
                }
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            } catch (SQLException e) {
                System.err.println("DB Error: " + e.getMessage());
            }
        }
    }

    public void stop() {
        running = false;
    }
}
