package com.example.coordinate.csv;

import com.example.coordinate.model.BLH;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvCoordinateReader {

    public static List<BLH> read(InputStream stream) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        List<BLH> result = new ArrayList<>();

        String line;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.toLowerCase().startsWith("lat")) {
                continue;
            }

            String[] parts = trimmed.split(",");
            if (parts.length < 2) {
                continue;
            }

            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            result.add(new BLH(lat, lon, 0));
        }

        return result;
    }
}
