package com.example.coordinate.parser;

import com.example.coordinate.model.BLH;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Wgs84ParserTest {

    private final Wgs84Parser parser = new Wgs84Parser();

    @Test
    void parseSimpleDd() {
        BLH p = parser.parse("48.07068, 37.73036");
        assertEquals(48.07068, p.getLatitude(), 1e-9);
        assertEquals(37.73036, p.getLongitude(), 1e-9);
    }

    @Test
    void parseDirectionalDd() {
        BLH p = parser.parse("N 48.07068 E 37.73036");
        assertEquals(48.07068, p.getLatitude(), 1e-9);
        assertEquals(37.73036, p.getLongitude(), 1e-9);
    }
}
