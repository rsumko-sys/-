package com.example.coordinate.model;

import java.io.Serializable;

public class UTMPoint implements Serializable {
    private int zone;
    private char hemisphere;
    private double easting;
    private double northing;

    public UTMPoint() {
    }

    public UTMPoint(int zone, char hemisphere, double easting, double northing) {
        validate(zone, hemisphere, easting, northing);
        this.zone = zone;
        this.hemisphere = hemisphere;
        this.easting = easting;
        this.northing = northing;
    }

    private void validate(int zone, char hem, double easting, double northing) {
        if (zone < 1 || zone > 60) throw new IllegalArgumentException("UTM zone must be [1,60]");
        if (hem != 'N' && hem != 'S') throw new IllegalArgumentException("Hemisphere must be N or S");
        if (easting < 100000 || easting > 1000000) throw new IllegalArgumentException("Easting out of range");
        if (northing < 0 || northing > 10000000) throw new IllegalArgumentException("Northing out of range");
    }

    public int getZone() {
        return zone;
    }

    public void setZone(int zone) {
        this.zone = zone;
    }

    public char getHemisphere() {
        return hemisphere;
    }

    public void setHemisphere(char hemisphere) {
        this.hemisphere = hemisphere;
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
        return String.format("%d%c %.3f %.3f", zone, hemisphere, easting, northing);
    }
}
