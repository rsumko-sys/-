package com.example.coordinate.config;

import com.example.coordinate.converter.CoreConverter;
import org.opengis.referencing.FactoryException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CoordinateConfig {

    @Bean
    public CoreConverter coreConverter() throws FactoryException {
        return new CoreConverter();
    }
}
