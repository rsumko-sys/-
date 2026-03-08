package com.example.coordinate.model;

import java.io.Serializable;
import java.util.Objects;

public class BLH implements Serializable {
    private double latitude;
    private double longitude;
    private double height;

    public BLH() {
    }

    public BLH(double latitude, double longitude, double height) {
        validateLatitude(latitude);
        validateLongitude(longitude);
        this.latitude = latitude;
        this.longitude = longitude;
        this.height = height;
    }

    private void validateLatitude(double lat) {
        if (lat < -90 || lat > 90) {
            throw new IllegalArgumentException("Latitude must be in range [-90, 90]");
        }
    }

    private void validateLongitude(double lon) {
        if (lon < -180 || lon > 180) {
            throw new IllegalArgumentException("Longitude must be in range [-180, 180]");
        }
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        validateLatitude(latitude);
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        validateLongitude(longitude);
        this.longitude = longitude;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BLH)) return false;
        BLH blh = (BLH) o;
        return Double.compare(blh.latitude, latitude) == 0
                && Double.compare(blh.longitude, longitude) == 0
                && Double.compare(blh.height, height) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude, height);
    }

    @Override
    public String toString() {
        return String.format("BLH{lat=%.8f, lon=%.8f, h=%.3f}", latitude, longitude, height);
    }
}
