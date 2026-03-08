package com.example.coordinate.converter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CoreConverterZoneTest {

    @Test
    void zoneRulesWithoutGeoTools() throws Exception {
        CoreConverter converter = new CoreConverter();

        assertEquals(4, converter.getSk42Zone(23.9999));
        assertEquals(5, converter.getSk42Zone(24.0));
        assertEquals(6, converter.getSk42Zone(30.0));
        assertEquals(7, converter.getSk42Zone(36.0));

        assertEquals(4, converter.getUcs2000ZoneBasedZone(23.9));
        assertEquals(5, converter.getUcs2000ZoneBasedZone(24.0));
        assertEquals(6, converter.getUcs2000ZoneBasedZone(30.0));
        assertEquals(7, converter.getUcs2000ZoneBasedZone(36.0));

        assertEquals(21.0, converter.getUcs2000CmBasedCentralMeridian(23.9), 1e-9);
        assertEquals(27.0, converter.getUcs2000CmBasedCentralMeridian(24.0), 1e-9);
        assertEquals(33.0, converter.getUcs2000CmBasedCentralMeridian(30.0), 1e-9);
        assertEquals(39.0, converter.getUcs2000CmBasedCentralMeridian(36.0), 1e-9);
    }
}
