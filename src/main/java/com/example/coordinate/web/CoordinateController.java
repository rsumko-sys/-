package com.example.coordinate.web;

import com.example.coordinate.exception.BadRequestException;
import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;
import com.example.coordinate.service.PipelineConversionService;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coordinates")
public class CoordinateController {

    private final PipelineConversionService pipelineService;

    public CoordinateController(PipelineConversionService pipelineService) {
        this.pipelineService = pipelineService;
    }

    @PostMapping("/convert")
    public ResponseEntity<ConversionResult> convert(@RequestBody ConvertRequest request) throws Exception {

        if (request == null || request.getInput() == null || request.getInput().trim().isEmpty()) {
            throw new BadRequestException("Empty input");
        }

        return ResponseEntity.ok(toResponse(pipelineService.convertUnified(request.getInput())));
    }

    @PostMapping("/convert/batch")
    public List<ConversionResult> convertBatch(@RequestBody List<String> coords) throws Exception {
        List<ConversionResult> result = new ArrayList<>();
        for (PipelineConversionService.PipelineResult item : pipelineService.convertUnifiedBatch(coords)) {
            result.add(toResponse(item));
        }
        return result;
    }

    @PostMapping("/convert/pipeline")
    public ResponseEntity<ConversionResult> convertPipeline(@RequestBody ConvertRequest request) throws Exception {
        if (request == null || request.getInput() == null || request.getInput().trim().isEmpty()) {
            throw new BadRequestException("Empty input");
        }

        return ResponseEntity.ok(toResponse(pipelineService.convertPipelineOnly(request.getInput())));
    }

    @PostMapping("/convert/pipeline/batch")
    public List<ConversionResult> convertPipelineBatch(@RequestBody List<String> coords) throws Exception {
        List<ConversionResult> result = new ArrayList<>();
        for (PipelineConversionService.PipelineResult item : pipelineService.convertPipelineBatch(coords)) {
            result.add(toResponse(item));
        }
        return result;
    }

    private ConversionResult toResponse(PipelineConversionService.PipelineResult item) {
        ConversionResult result = new ConversionResult();
        result.setOriginalInput(item.getOriginalInput());
        result.setCleanedInput(item.getCleanedInput());
        result.setDetectedFormat(item.getDetectedFormat().name());
        result.setWgs84(item.getWgs84());
        result.setSk42(item.getSk42());
        result.setUsk2000ZoneBased(item.getUsk2000ZoneBased());
        result.setUsk2000CmBased(item.getUsk2000CmBased());
        result.setMagneticDeclination(item.getMagneticDeclination());
        return result;
    }

    public static class ConvertRequest {
        private String input;

        public String getInput() {
            return input;
        }

        public void setInput(String input) {
            this.input = input;
        }
    }

    public static class ConversionResult {
        private String detectedFormat;
        private String originalInput;
        private String cleanedInput;
        private BLH wgs84;
        private XYH sk42;
        private XYH usk2000ZoneBased;
        private XYH usk2000CmBased;
        private double magneticDeclination;

        public String getDetectedFormat() {
            return detectedFormat;
        }

        public void setDetectedFormat(String detectedFormat) {
            this.detectedFormat = detectedFormat;
        }

        public String getOriginalInput() {
            return originalInput;
        }

        public void setOriginalInput(String originalInput) {
            this.originalInput = originalInput;
        }

        public String getCleanedInput() {
            return cleanedInput;
        }

        public void setCleanedInput(String cleanedInput) {
            this.cleanedInput = cleanedInput;
        }

        public BLH getWgs84() {
            return wgs84;
        }

        public void setWgs84(BLH wgs84) {
            this.wgs84 = wgs84;
        }

        public XYH getSk42() {
            return sk42;
        }

        public void setSk42(XYH sk42) {
            this.sk42 = sk42;
        }

        public XYH getUsk2000ZoneBased() {
            return usk2000ZoneBased;
        }

        public void setUsk2000ZoneBased(XYH usk2000ZoneBased) {
            this.usk2000ZoneBased = usk2000ZoneBased;
        }

        public XYH getUsk2000CmBased() {
            return usk2000CmBased;
        }

        public void setUsk2000CmBased(XYH usk2000CmBased) {
            this.usk2000CmBased = usk2000CmBased;
        }

        public double getMagneticDeclination() {
            return magneticDeclination;
        }

        public void setMagneticDeclination(double magneticDeclination) {
            this.magneticDeclination = magneticDeclination;
        }
    }
}
