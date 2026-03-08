package com.example.coordinate.model;

import java.io.Serializable;

public class Degrees implements Serializable {
    private int degrees;
    private int minutes;
    private double seconds;
    private char hemisphere;

    public Degrees() {
    }

    public Degrees(int degrees, int minutes, double seconds, char hemisphere) {
        validate(degrees, minutes, seconds, hemisphere);
        this.degrees = degrees;
        this.minutes = minutes;
        this.seconds = seconds;
        this.hemisphere = hemisphere;
    }

    private void validate(int deg, int min, double sec, char hem) {
        if (min < 0 || min >= 60) {
            throw new IllegalArgumentException("Minutes must be [0,59]");
        }
        if (sec < 0 || sec >= 60) {
            throw new IllegalArgumentException("Seconds must be [0,60)");
        }
        if ("NSEW".indexOf(hem) < 0) {
            throw new IllegalArgumentException("Hemisphere must be N/S/E/W");
        }
        if ((hem == 'N' || hem == 'S') && (deg < 0 || deg > 90)) {
            throw new IllegalArgumentException("Latitude degrees must be [0,90]");
        }
        if ((hem == 'E' || hem == 'W') && (deg < 0 || deg > 180)) {
            throw new IllegalArgumentException("Longitude degrees must be [0,180]");
        }
    }

    public double toDecimal() {
        double value = degrees + (minutes / 60.0) + (seconds / 3600.0);
        return (hemisphere == 'S' || hemisphere == 'W') ? -value : value;
    }

    public int getDegrees() {
        return degrees;
    }

    public void setDegrees(int degrees) {
        this.degrees = degrees;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public double getSeconds() {
        return seconds;
    }

    public void setSeconds(double seconds) {
        this.seconds = seconds;
    }

    public char getHemisphere() {
        return hemisphere;
    }

    public void setHemisphere(char hemisphere) {
        this.hemisphere = hemisphere;
    }

    @Override
    public String toString() {
        return String.format("%ddeg%d'%.4f\"%c", degrees, minutes, seconds, hemisphere);
    }
}
