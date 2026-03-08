package com.example.coordinate.model;

import java.io.Serializable;
import java.util.Objects;

public class XYH implements Serializable {
    private double x;
    private double y;
    private double height;
    private Integer zone;

    public XYH() {
    }

    public XYH(double x, double y, double height) {
        this.x = x;
        this.y = y;
        this.height = height;
    }

    public XYH(double x, double y, double height, Integer zone) {
        this.x = x;
        this.y = y;
        this.height = height;
        this.zone = zone;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public Integer getZone() {
        return zone;
    }

    public void setZone(Integer zone) {
        this.zone = zone;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof XYH)) return false;
        XYH xyh = (XYH) o;
        return Double.compare(xyh.x, x) == 0
                && Double.compare(xyh.y, y) == 0
                && Double.compare(xyh.height, height) == 0
                && Objects.equals(zone, xyh.zone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, height, zone);
    }

    @Override
    public String toString() {
        return String.format("XYH{x=%.3f, y=%.3f, h=%.3f, zone=%s}", x, y, height, zone);
    }
}
