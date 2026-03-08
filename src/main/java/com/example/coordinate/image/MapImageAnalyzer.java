package com.example.coordinate.image;

import java.awt.image.BufferedImage;

public class MapImageAnalyzer {

    private MapImageAnalyzer() {
    }

    public static double[] estimateCoordinate(BufferedImage image) {
        double lat = 0;
        double lon = 0;

        if (image == null) {
            return new double[] {lat, lon};
        }

        // TODO: detect map grid
        // TODO: OCR coordinate labels
        // TODO: estimate coordinate by grid geometry
        return new double[] {lat, lon};
    }
}
