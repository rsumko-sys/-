package com.example.coordinate.pipeline.stages;

import com.example.coordinate.detector.CoordinateDetector;
import com.example.coordinate.pipeline.CoordinateStage;

public class DetectStage implements CoordinateStage<String, CoordinateDetector.CoordinateFormat> {

    @Override
    public CoordinateDetector.CoordinateFormat process(String input) {
        return CoordinateDetector.detect(input);
    }
}
