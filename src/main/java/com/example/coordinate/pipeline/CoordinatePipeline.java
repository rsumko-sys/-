package com.example.coordinate.pipeline;

import java.util.ArrayList;
import java.util.List;

public class CoordinatePipeline {

    private final List<CoordinateStage<Object, Object>> stages = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public CoordinatePipeline addStage(CoordinateStage<?, ?> stage) {
        stages.add((CoordinateStage<Object, Object>) stage);
        return this;
    }

    public Object execute(Object input) throws Exception {
        Object data = input;
        for (CoordinateStage<Object, Object> stage : stages) {
            data = stage.process(data);
        }
        return data;
    }
}
