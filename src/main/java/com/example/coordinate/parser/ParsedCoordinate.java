package com.example.coordinate.parser;

import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;

public class ParsedCoordinate {
    private BLH blh;
    private XYH xyh;
    private boolean cmBased;
    private Double centralMeridian;

    public static ParsedCoordinate fromBLH(BLH blh) {
        ParsedCoordinate p = new ParsedCoordinate();
        p.setBlh(blh);
        return p;
    }

    public static ParsedCoordinate fromXYH(XYH xyh) {
        ParsedCoordinate p = new ParsedCoordinate();
        p.setXyh(xyh);
        return p;
    }

    public BLH getBlh() {
        return blh;
    }

    public void setBlh(BLH blh) {
        this.blh = blh;
    }

    public XYH getXyh() {
        return xyh;
    }

    public void setXyh(XYH xyh) {
        this.xyh = xyh;
    }

    public boolean isCmBased() {
        return cmBased;
    }

    public void setCmBased(boolean cmBased) {
        this.cmBased = cmBased;
    }

    public Double getCentralMeridian() {
        return centralMeridian;
    }

    public void setCentralMeridian(Double centralMeridian) {
        this.centralMeridian = centralMeridian;
    }
}
