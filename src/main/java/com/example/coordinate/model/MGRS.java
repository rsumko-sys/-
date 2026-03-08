package com.example.coordinate.model;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MGRS implements Serializable {
    private int zone;
    private char zoneLetter;
    private String square;
    private double easting;
    private double northing;

    private static final Pattern MGRS_PATTERN =
            Pattern.compile("(\\d{1,2})([A-Z])\\s*([A-Z]{2})\\s*(\\d+)\\s*(\\d+)");

    public MGRS() {
    }

    public MGRS(int zone, char zoneLetter, String square, double easting, double northing) {
        validate(zone, zoneLetter, square, easting, northing);
        this.zone = zone;
        this.zoneLetter = zoneLetter;
        this.square = square;
        this.easting = easting;
        this.northing = northing;
    }

    private void validate(int zone, char zoneLetter, String square, double easting, double northing) {
        if (zone < 1 || zone > 60) throw new IllegalArgumentException("MGRS zone must be [1,60]");
        if (zoneLetter < 'A' || zoneLetter > 'Z' || zoneLetter == 'I' || zoneLetter == 'O') {
            throw new IllegalArgumentException("Invalid zone letter");
        }
        if (square == null || !square.matches("[A-Z]{2}")) {
            throw new IllegalArgumentException("MGRS square must contain two letters");
        }
        if (easting < 0 || easting > 100000) throw new IllegalArgumentException("Easting out of range");
        if (northing < 0 || northing > 100000) throw new IllegalArgumentException("Northing out of range");
    }

    public static MGRS parse(String text) {
        Matcher m = MGRS_PATTERN.matcher(text.trim().toUpperCase());
        if (!m.matches()) {
            throw new IllegalArgumentException("Invalid MGRS format: " + text);
        }
        return new MGRS(
                Integer.parseInt(m.group(1)),
                m.group(2).charAt(0),
                m.group(3),
                Double.parseDouble(m.group(4)),
                Double.parseDouble(m.group(5))
        );
    }

    public int getZone() {
        return zone;
    }

    public void setZone(int zone) {
        this.zone = zone;
    }

    public char getZoneLetter() {
        return zoneLetter;
    }

    public void setZoneLetter(char zoneLetter) {
        this.zoneLetter = zoneLetter;
    }

    public String getSquare() {
        return square;
    }

    public void setSquare(String square) {
        this.square = square;
    }

    public double getEasting() {
        return easting;
    }

    public void setEasting(double easting) {
        this.easting = easting;
    }

    public double getNorthing() {
        return northing;
    }

    public void setNorthing(double northing) {
        this.northing = northing;
    }

    @Override
    public String toString() {
        return String.format("%d%c %s %.0f %.0f", zone, zoneLetter, square, easting, northing);
    }
}
