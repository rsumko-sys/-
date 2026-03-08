package com.example.coordinate.converter;

import com.example.coordinate.model.BLH;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

public class MagneticDeclination {
    private static final Logger log = LoggerFactory.getLogger(MagneticDeclination.class);

    public static double getDeclination(BLH blh) {
        return getDeclination(blh, LocalDate.now());
    }

    public static double getDeclination(BLH blh, LocalDate date) {
        log.warn("MagneticDeclination is a stub. Returning 0.0");
        return 0.0;
    }
}
