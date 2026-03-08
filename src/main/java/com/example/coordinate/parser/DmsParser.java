package com.example.coordinate.parser;

import com.example.coordinate.exception.BadRequestException;
import com.example.coordinate.model.BLH;
import com.example.coordinate.model.Degrees;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DmsParser {

    private static final Pattern DMS_TOKEN = Pattern.compile(
            "(\\d{1,3})\\s*[deg\\u00B0\\u00BA]\\s*(\\d{1,2})\\s*['\\u2019\\u2032]\\s*(\\d{1,2}(?:\\.\\d+)?)\\s*[\"\\u201D\\u2033]?\\s*([NSEW])",
            Pattern.CASE_INSENSITIVE
    );

    public BLH parse(String input) {
        Matcher matcher = DMS_TOKEN.matcher(input);
        Degrees lat = null;
        Degrees lon = null;

        while (matcher.find()) {
            Degrees d = new Degrees(
                    Integer.parseInt(matcher.group(1)),
                    Integer.parseInt(matcher.group(2)),
                    Double.parseDouble(matcher.group(3)),
                    matcher.group(4).toUpperCase().charAt(0)
            );
            if (d.getHemisphere() == 'N' || d.getHemisphere() == 'S') {
                lat = d;
            } else {
                lon = d;
            }
        }

        if (lat == null || lon == null) {
            throw new BadRequestException("Could not parse WGS84 DMS");
        }

        return new BLH(lat.toDecimal(), lon.toDecimal(), 0);
    }
}
