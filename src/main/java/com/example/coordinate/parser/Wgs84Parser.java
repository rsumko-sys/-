package com.example.coordinate.parser;

import com.example.coordinate.exception.BadRequestException;
import com.example.coordinate.model.BLH;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Wgs84Parser {

    private static final Pattern SIMPLE_DD = Pattern.compile(
            "^\\s*([-+]?\\d{1,2}(?:\\.\\d+)?)\\s*[,;\\s]+\\s*([-+]?\\d{1,3}(?:\\.\\d+)?)\\s*$"
    );

    private static final Pattern DIR_DD = Pattern.compile(
            "^\\s*([NSEW])?\\s*(\\d{1,2}(?:\\.\\d+)?)\\s*[deg\\u00B0\\u00BA]?\\s*[,;\\s]+\\s*([NSEW])?\\s*(\\d{1,3}(?:\\.\\d+)?)\\s*[deg\\u00B0\\u00BA]?\\s*([NSEW])?\\s*$",
            Pattern.CASE_INSENSITIVE
    );

    public BLH parse(String input) {
        Matcher simple = SIMPLE_DD.matcher(input);
        if (simple.matches()) {
            return new BLH(
                    Double.parseDouble(simple.group(1)),
                    Double.parseDouble(simple.group(2)),
                    0
            );
        }

        Matcher dir = DIR_DD.matcher(input);
        if (dir.matches()) {
            String d1 = normalize(dir.group(1));
            double v1 = Double.parseDouble(dir.group(2));
            String d2 = normalize(dir.group(3));
            double v2 = Double.parseDouble(dir.group(4));
            String trailing = normalize(dir.group(5));

            double lat;
            double lon;

            if ("N".equals(d1) || "S".equals(d1)) {
                lat = applyHemisphere(v1, d1);
                if ("E".equals(d2) || "W".equals(d2)) {
                    lon = applyHemisphere(v2, d2);
                } else if ("E".equals(trailing) || "W".equals(trailing)) {
                    lon = applyHemisphere(v2, trailing);
                } else {
                    lon = v2;
                }
                return new BLH(lat, lon, 0);
            }

            if ("E".equals(d1) || "W".equals(d1)) {
                lon = applyHemisphere(v1, d1);
                if ("N".equals(d2) || "S".equals(d2)) {
                    lat = applyHemisphere(v2, d2);
                } else if ("N".equals(trailing) || "S".equals(trailing)) {
                    lat = applyHemisphere(v2, trailing);
                } else {
                    lat = v2;
                }
                return new BLH(lat, lon, 0);
            }

            lat = ("S".equals(d1) || "S".equals(d2) || "S".equals(trailing)) ? -Math.abs(v1) : v1;
            lon = ("W".equals(d1) || "W".equals(d2) || "W".equals(trailing)) ? -Math.abs(v2) : v2;
            return new BLH(lat, lon, 0);
        }

        throw new BadRequestException("Could not parse WGS84 DD");
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

    private static double applyHemisphere(double value, String hemisphere) {
        if ("S".equals(hemisphere) || "W".equals(hemisphere)) {
            return -Math.abs(value);
        }
        return Math.abs(value);
    }
}
