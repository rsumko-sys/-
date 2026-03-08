package com.example.coordinate.pipeline.stages;

import com.example.coordinate.model.BLH;
import com.example.coordinate.parser.Wgs84Parser;
import com.example.coordinate.pipeline.CoordinateStage;

public class ParseStage implements CoordinateStage<String, BLH> {

    private final Wgs84Parser parser = new Wgs84Parser();

    @Override
    public BLH process(String input) {
        return parser.parse(input);
    }
}
