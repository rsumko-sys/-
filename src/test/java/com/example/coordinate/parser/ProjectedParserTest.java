package com.example.coordinate.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectedParserTest {

    private final ProjectedParser parser = new ProjectedParser();

    @Test
    void parseZoneBased() {
        ParsedCoordinate p = parser.parse("5327170 7405496 7");
        assertNotNull(p.getXyh());
        assertEquals(7, p.getXyh().getZone());
        assertFalse(p.isCmBased());
    }

    @Test
    void parseCmBased() {
        ParsedCoordinate p = parser.parse("5327170 7405496 39");
        assertTrue(p.isCmBased());
        assertEquals(39.0, p.getCentralMeridian(), 1e-9);
    }
}
