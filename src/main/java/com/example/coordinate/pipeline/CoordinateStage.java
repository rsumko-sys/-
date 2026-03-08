package com.example.coordinate.pipeline;

public interface CoordinateStage<I, O> {

    O process(I input) throws Exception;
}
