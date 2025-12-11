package com.project.rttracking.detection;

import com.project.rttracking.model.DetectedObject;
import java.util.List;

public interface Detector {
    List<DetectedObject> detectObjects(Long sessionId);
}
