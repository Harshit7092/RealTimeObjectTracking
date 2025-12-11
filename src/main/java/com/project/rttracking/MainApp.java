package com.project.rttracking;

import com.project.rttracking.dao.*;
import com.project.rttracking.detection.*;
import com.project.rttracking.model.*;
import com.project.rttracking.threads.*;

public class MainApp {

    public static void main(String[] args) {
        try {
            DetectionSessionDAO sessionDAO = new DetectionSessionDAO();
            DetectionSession session = new DetectionSession("Auto Session");
            Long sessionId = sessionDAO.save(session);

            System.out.println("Session created: " + sessionId);

            DetectedObjectDAO objDAO = new DetectedObjectDAO();
            Detector detector = new ColorBasedDetector();

            DetectionTask task = new DetectionTask(sessionId, detector, objDAO);
            Thread t = new Thread(task);
            t.start();

            Thread.sleep(8000);

            task.stop();
            t.interrupt();

            session.endSession();
            sessionDAO.save(session);

            System.out.println("Done. Check DB.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
