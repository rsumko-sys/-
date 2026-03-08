package com.example.coordinate.converter;

import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CoreConverterRoundTripTest {

    @Test
    @Disabled("requires NTv2 grid and verified axis order")
    void wgs84_sk42_roundTrip() throws Exception {

        CoreConverter converter = new CoreConverter();

        BLH original = new BLH(
                48.07068,
                37.73036,
                0
        );

        XYH projected = converter.wgs84ToSk42Proj(original);

        BLH back = converter.sk42ProjToWgs84(projected);

        assertEquals(original.getLatitude(), back.getLatitude(), 0.00001);
        assertEquals(original.getLongitude(), back.getLongitude(), 0.00001);
    }

    @Test
    @Disabled("requires NTv2 grid")
    void wgs84_usk2000_roundTrip() throws Exception {

        CoreConverter converter = new CoreConverter();

        BLH original = new BLH(
                48.07068,
                37.73036,
                0
        );

        XYH proj = converter.wgs84ToUcs2000ZoneBasedProj(original);

        BLH back = converter.ucs2000ZoneBasedProjToWgs84(proj);

        assertEquals(original.getLatitude(), back.getLatitude(), 0.00001);
        assertEquals(original.getLongitude(), back.getLongitude(), 0.00001);
    }
}
