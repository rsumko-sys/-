package com.example.coordinate.detector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CoordinateDetector {
    private static final Logger log = LoggerFactory.getLogger(CoordinateDetector.class);

    public enum CoordinateFormat {
        WGS84_DD,
        WGS84_DMS,
        MGRS,
        UTM,
        SK42,
        USK2000,
        UNKNOWN
    }

    private static final Pattern WGS_DD_COMMA = Pattern.compile(
            "^\\s*([-+]?\\d{1,2}(?:\\.\\d+)?)\\s*[,;\\s]+\\s*([-+]?\\d{1,3}(?:\\.\\d+)?)\\s*$"
    );

    private static final Pattern WGS_DD_DIR = Pattern.compile(
            "^\\s*([NSEW])?\\s*(\\d{1,2}(?:\\.\\d+)?)\\s*deg?\\s*[,;\\s]+\\s*([NSEW])?\\s*(\\d{1,3}(?:\\.\\d+)?)\\s*deg?\\s*([NSEW])?\\s*$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern WGS_DMS = Pattern.compile(
            ".*\\d{1,3}\\s*[deg\\u00B0\\u00BA]\\s*\\d{1,2}\\s*['\\u2019\\u2032]\\s*\\d{1,2}(?:\\.\\d+)?\\s*[\"\\u201D\\u2033]?\\s*[NSEW].*",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern MGRS_PATTERN = Pattern.compile(
            "\\b\\d{1,2}[C-HJ-NP-X][A-HJ-NP-Z]{2}\\d{2,10}\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern UTM_PATTERN = Pattern.compile(
            "\\b\\d{1,2}[NS]\\s+\\d+(?:\\.\\d+)?\\s+\\d+(?:\\.\\d+)?\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PROJECTED_PATTERN = Pattern.compile(
            "^\\s*(\\d{6,8}(?:\\.\\d+)?)\\s+[ ,;]?\\s*(\\d{6,8}(?:\\.\\d+)?)(?:\\s+[ ,;]?\\s*(\\d{1,2}|21|27|33|39))?\\s*$"
    );

    public static CoordinateFormat detect(String input) {
        if (input == null || input.trim().isEmpty()) {
            return CoordinateFormat.UNKNOWN;
        }

        String cleaned = cleanInput(input);
        log.debug("Detecting format for: {}", cleaned);

        if (MGRS_PATTERN.matcher(cleaned.replaceAll("\\s+", "")).matches()) {
            return CoordinateFormat.MGRS;
        }

        if (UTM_PATTERN.matcher(cleaned).matches()) {
            return CoordinateFormat.UTM;
        }

        if (WGS_DMS.matcher(cleaned).matches()) {
            return CoordinateFormat.WGS84_DMS;
        }

        if (WGS_DD_COMMA.matcher(cleaned).matches() || WGS_DD_DIR.matcher(cleaned).matches()) {
            return CoordinateFormat.WGS84_DD;
        }

        Matcher projected = PROJECTED_PATTERN.matcher(cleaned);
        if (projected.matches()) {
            String zoneOrCm = projected.group(3);
            if (zoneOrCm != null) {
                if ("21".equals(zoneOrCm) || "27".equals(zoneOrCm) || "33".equals(zoneOrCm) || "39".equals(zoneOrCm)) {
                    return CoordinateFormat.USK2000;
                }
                return CoordinateFormat.SK42;
            }
            return CoordinateFormat.SK42;
        }

        return CoordinateFormat.UNKNOWN;
    }

    public static String cleanInput(String dirtyText) {
        if (dirtyText == null) {
            return "";
        }
        return dirtyText
                .trim()
                .replaceAll("[\\t\\n\\r]+", " ")
                .replaceAll("\\s+", " ");
    }
}
