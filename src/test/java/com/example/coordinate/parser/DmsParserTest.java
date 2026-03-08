package com.example.coordinate.parser;

import com.example.coordinate.model.BLH;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DmsParserTest {

    private final DmsParser parser = new DmsParser();

    @Test
    void parseDms() {
        BLH p = parser.parse("48\u00B004'14.448\"N 37\u00B043'49.296\"E");
        assertEquals(48.07068, p.getLatitude(), 1e-5);
        assertEquals(37.73036, p.getLongitude(), 1e-5);
    }
}
