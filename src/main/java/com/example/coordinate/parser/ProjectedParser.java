package com.example.coordinate.parser;

import com.example.coordinate.exception.BadRequestException;
import com.example.coordinate.model.XYH;

public class ProjectedParser {

    public ParsedCoordinate parse(String input) {
        String[] parts = input.trim().split("[,;\\s]+");
        if (parts.length < 2) {
            throw new BadRequestException("Not enough data for projected coordinates");
        }

        double x = parseDouble(parts[0], "x");
        double y = parseDouble(parts[1], "y");

        Integer zone = null;
        boolean cmBased = false;
        Double cm = null;

        if (parts.length >= 3) {
            int third = parseInt(parts[2], "zone/CM");
            zone = third;
            if (third == 21 || third == 27 || third == 33 || third == 39) {
                cmBased = true;
                cm = (double) third;
            }
        }

        ParsedCoordinate parsed = ParsedCoordinate.fromXYH(new XYH(x, y, 0, zone));
        parsed.setCmBased(cmBased);
        parsed.setCentralMeridian(cm);
        return parsed;
    }

    private double parseDouble(String value, String field) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new BadRequestException("Invalid number for " + field + ": " + value);
        }
    }

    private int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new BadRequestException("Invalid integer for " + field + ": " + value);
        }
    }
}
