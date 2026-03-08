package com.example.coordinate.pipeline.stages;

import com.example.coordinate.converter.CoreConverter;
import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;
import com.example.coordinate.pipeline.CoordinateStage;

public class TransformStage implements CoordinateStage<BLH, XYH> {

    private final CoreConverter converter;

    public TransformStage(CoreConverter converter) {
        this.converter = converter;
    }

    @Override
    public XYH process(BLH input) throws Exception {
        return converter.wgs84ToSk42Proj(input);
    }
}
