package com.example.coordinate.converter;

import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CoreConverterRoundTripBoundaryTest {

    private static final double LAT = 48.07068;

    @ParameterizedTest
    @ValueSource(doubles = {23.9999, 24.0, 29.9999, 30.0, 35.9999, 36.0})
    @Disabled("requires NTv2 grid and verified axis order")
    void wgs84_sk42_roundTrip_boundaries(double lon) throws Exception {
        CoreConverter converter = new CoreConverter();
        BLH original = new BLH(LAT, lon, 0);
        XYH projected = converter.wgs84ToSk42Proj(original);
        BLH back = converter.sk42ProjToWgs84(projected);

        assertEquals(original.getLatitude(), back.getLatitude(), 1e-5);
        assertEquals(original.getLongitude(), back.getLongitude(), 1e-5);
    }

    @ParameterizedTest
    @ValueSource(doubles = {23.9999, 24.0, 29.9999, 30.0, 35.9999, 36.0})
    @Disabled("requires NTv2 grid and verified axis order")
    void wgs84_ucs2000_zone_roundTrip_boundaries(double lon) throws Exception {
        CoreConverter converter = new CoreConverter();
        BLH original = new BLH(LAT, lon, 0);
        XYH projected = converter.wgs84ToUcs2000ZoneBasedProj(original);
        BLH back = converter.ucs2000ZoneBasedProjToWgs84(projected);

        assertEquals(original.getLatitude(), back.getLatitude(), 1e-5);
        assertEquals(original.getLongitude(), back.getLongitude(), 1e-5);
    }

    @ParameterizedTest
    @ValueSource(doubles = {23.9999, 24.0, 29.9999, 30.0, 35.9999, 36.0})
    @Disabled("requires NTv2 grid and verified axis order")
    void wgs84_ucs2000_cm_roundTrip_boundaries(double lon) throws Exception {
        CoreConverter converter = new CoreConverter();
        BLH original = new BLH(LAT, lon, 0);
        XYH projected = converter.wgs84ToUcs2000CmBasedProj(original);
        double cm = converter.getUcs2000CmBasedCentralMeridian(lon);
        BLH back = converter.ucs2000CmBasedProjToWgs84(projected, cm);

        assertEquals(original.getLatitude(), back.getLatitude(), 1e-5);
        assertEquals(original.getLongitude(), back.getLongitude(), 1e-5);
    }
}
