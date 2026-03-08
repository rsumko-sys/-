package com.example.coordinate.pipeline.stages;

import com.example.coordinate.model.BLH;
import com.example.coordinate.parser.DmsParser;
import com.example.coordinate.pipeline.CoordinateStage;

public class DmsParseStage implements CoordinateStage<String, BLH> {

    private final DmsParser parser = new DmsParser();

    @Override
    public BLH process(String input) {
        return parser.parse(input);
    }
}
