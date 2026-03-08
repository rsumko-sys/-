package com.example.coordinate.web;

import com.example.coordinate.dataset.Dataset;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/map")
public class MapController {

    @PostMapping("/dataset")
    public Dataset createDataset(@RequestBody Dataset dataset) {
        return dataset;
    }
}
