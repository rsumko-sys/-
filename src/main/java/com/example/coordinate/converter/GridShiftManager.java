package com.example.coordinate.converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.concurrent.ConcurrentHashMap;

public class GridShiftManager {
    private static final Logger log = LoggerFactory.getLogger(GridShiftManager.class);

    public static final String UKRAINE_GRID = "UA_and_Kiev_DZK_9m.gsb";

    private static final ConcurrentHashMap<String, URL> CACHE = new ConcurrentHashMap<>();

    public static URL loadGridFromClasspath(String gridName) throws IOException {
        String key = "cp:" + gridName;
        URL cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        String resourcePath = "/org/geotools/referencing/factory/gridshift/" + gridName;
        URL url = GridShiftManager.class.getResource(resourcePath);
        if (url == null) {
            throw new FileNotFoundException("Grid not found in classpath: " + resourcePath);
        }

        CACHE.put(key, url);
        log.info("Grid loaded from classpath: {}", gridName);
        return url;
    }

    public static URL loadGridFromFile(String filePath) throws IOException {
        String key = "file:" + filePath;
        URL cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("Grid file not found: " + filePath);
        }

        URL url = file.toURI().toURL();
        CACHE.put(key, url);
        log.info("Grid loaded from file: {}", filePath);
        return url;
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
