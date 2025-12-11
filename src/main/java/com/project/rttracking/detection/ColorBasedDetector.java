package com.project.rttracking.detection;

import com.project.rttracking.model.DetectedObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ColorBasedDetector implements Detector {

    private final Random random = new Random();

    @Override
    public List<DetectedObject> detectObjects(Long sessionId) {
        List<DetectedObject> list = new ArrayList<>();
        int count = random.nextInt(4);

        for (int i = 0; i < count; i++) {
            int x = random.nextInt(640);
            int y = random.nextInt(480);
            int w = 50 + random.nextInt(100);
            int h = 50 + random.nextInt(100);
            double conf = 0.5 + random.nextDouble();

            list.add(new DetectedObject(sessionId, "SimObject", conf, x, y, w, h));
        }
        return list;
    }
}
