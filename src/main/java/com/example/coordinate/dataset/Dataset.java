package com.example.coordinate.dataset;

import java.util.List;

public class Dataset {

    private String id;
    private String name;
    private List<CoordinatePoint> points;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<CoordinatePoint> getPoints() {
        return points;
    }

    public void setPoints(List<CoordinatePoint> points) {
        this.points = points;
    }
}
