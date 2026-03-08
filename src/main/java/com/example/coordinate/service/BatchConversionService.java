package com.example.coordinate.service;

import com.example.coordinate.converter.CoreConverter;
import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;

import java.util.ArrayList;
import java.util.List;

public class BatchConversionService {

    private final CoreConverter converter;

    public BatchConversionService(CoreConverter converter) {
        this.converter = converter;
    }

    public List<XYH> convertBatch(List<BLH> points) throws Exception {
        List<XYH> result = new ArrayList<>();
        for (BLH p : points) {
            result.add(converter.wgs84ToSk42Proj(p));
        }
        return result;
    }
}
