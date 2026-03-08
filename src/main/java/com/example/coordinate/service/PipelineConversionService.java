package com.example.coordinate.service;

import com.example.coordinate.converter.CoreConverter;
import com.example.coordinate.converter.MagneticDeclination;
import com.example.coordinate.detector.CoordinateDetector;
import com.example.coordinate.exception.BadRequestException;
import com.example.coordinate.exception.UnsupportedFormatException;
import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;
import com.example.coordinate.parser.ParsedCoordinate;
import com.example.coordinate.parser.ProjectedParser;
import com.example.coordinate.pipeline.CoordinatePipeline;
import com.example.coordinate.pipeline.stages.DetectStage;
import com.example.coordinate.pipeline.stages.DmsParseStage;
import com.example.coordinate.pipeline.stages.ParseStage;
import com.example.coordinate.pipeline.stages.TransformStage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PipelineConversionService {

    private final CoreConverter converter;
    private final ProjectedParser projectedParser = new ProjectedParser();

    public PipelineConversionService(CoreConverter converter) {
        this.converter = converter;
    }

    public PipelineResult convertPipelineOnly(String input) throws Exception {
        String cleaned = CoordinateDetector.cleanInput(input);
        DetectStage detectStage = new DetectStage();
        CoordinateDetector.CoordinateFormat format = detectStage.process(cleaned);

        BLH wgs84;
        if (format == CoordinateDetector.CoordinateFormat.WGS84_DD) {
            wgs84 = new ParseStage().process(cleaned);
        } else if (format == CoordinateDetector.CoordinateFormat.WGS84_DMS) {
            wgs84 = new DmsParseStage().process(cleaned);
        } else {
            throw new UnsupportedFormatException("Pipeline endpoint supports WGS84_DD/WGS84_DMS only: " + format);
        }

        CoordinatePipeline pipeline = new CoordinatePipeline();
        if (format == CoordinateDetector.CoordinateFormat.WGS84_DD) {
            pipeline.addStage(new ParseStage());
        } else if (format == CoordinateDetector.CoordinateFormat.WGS84_DMS) {
            pipeline.addStage(new DmsParseStage());
        }

        pipeline.addStage(new TransformStage(converter));
        XYH sk42 = (XYH) pipeline.execute(cleaned);
        PipelineResult result = new PipelineResult();
        result.setOriginalInput(input);
        result.setCleanedInput(cleaned);
        result.setDetectedFormat(format);
        result.setWgs84(wgs84);
        result.setSk42(sk42);
        result.setMagneticDeclination(MagneticDeclination.getDeclination(wgs84));
        return result;
    }

    public List<PipelineResult> convertPipelineBatch(List<String> inputs) throws Exception {
        List<PipelineResult> result = new ArrayList<>();
        if (inputs == null) {
            return result;
        }
        for (String input : inputs) {
            result.add(convertPipelineOnly(input));
        }
        return result;
    }

    public PipelineResult convertUnified(String input) throws Exception {
        if (input == null || input.trim().isEmpty()) {
            throw new BadRequestException("Empty input");
        }

        String cleaned = CoordinateDetector.cleanInput(input);
        DetectStage detectStage = new DetectStage();
        CoordinateDetector.CoordinateFormat format = detectStage.process(cleaned);

        PipelineResult result = new PipelineResult();
        result.setOriginalInput(input);
        result.setCleanedInput(cleaned);
        result.setDetectedFormat(format);

        switch (format) {
            case WGS84_DD:
            case WGS84_DMS:
                PipelineResult pipeline = convertPipelineOnly(input);
                result.setWgs84(pipeline.getWgs84());
                result.setSk42(pipeline.getSk42());
                result.setMagneticDeclination(pipeline.getMagneticDeclination());
                fillProjectedFromWgs84(result.getWgs84(), result);
                break;
            case SK42:
                handleProjectedSk42(cleaned, result);
                break;
            case USK2000:
                handleProjectedUsk2000(cleaned, result);
                break;
            default:
                throw new UnsupportedFormatException("Format is not supported yet: " + format);
        }

        return result;
    }

    public List<PipelineResult> convertUnifiedBatch(List<String> inputs) throws Exception {
        List<PipelineResult> result = new ArrayList<>();
        if (inputs == null) {
            return result;
        }
        for (String input : inputs) {
            result.add(convertUnified(input));
        }
        return result;
    }

    private void fillProjectedFromWgs84(BLH wgs84, PipelineResult result) {
        try {
            if (result.getSk42() == null) {
                result.setSk42(converter.wgs84ToSk42Proj(wgs84));
            }
        } catch (Exception ignored) {
        }

        try {
            result.setUsk2000ZoneBased(converter.wgs84ToUcs2000ZoneBasedProj(wgs84));
        } catch (Exception ignored) {
        }

        try {
            result.setUsk2000CmBased(converter.wgs84ToUcs2000CmBasedProj(wgs84));
        } catch (Exception ignored) {
        }
    }

    private void handleProjectedSk42(String input, PipelineResult result) throws Exception {
        ParsedCoordinate parsed = projectedParser.parse(input);
        XYH xyh = parsed.getXyh();

        if (xyh.getZone() == null) {
            throw new BadRequestException("SK-42 requires zone");
        }

        result.setSk42(xyh);
        result.setWgs84(converter.sk42ProjToWgs84(xyh));
        result.setMagneticDeclination(MagneticDeclination.getDeclination(result.getWgs84()));
    }

    private void handleProjectedUsk2000(String input, PipelineResult result) throws Exception {
        ParsedCoordinate parsed = projectedParser.parse(input);
        XYH xyh = parsed.getXyh();

        if (parsed.isCmBased()) {
            if (parsed.getCentralMeridian() == null) {
                throw new BadRequestException("UCS-2000 CM-based requires central meridian");
            }
            result.setUsk2000CmBased(xyh);
            result.setWgs84(converter.ucs2000CmBasedProjToWgs84(xyh, parsed.getCentralMeridian()));
        } else {
            if (xyh.getZone() == null) {
                throw new BadRequestException("UCS-2000 zone-based requires zone");
            }
            result.setUsk2000ZoneBased(xyh);
            result.setWgs84(converter.ucs2000ZoneBasedProjToWgs84(xyh));
        }

        result.setMagneticDeclination(MagneticDeclination.getDeclination(result.getWgs84()));
    }

    public static class PipelineResult {
        private String originalInput;
        private String cleanedInput;
        private CoordinateDetector.CoordinateFormat detectedFormat;
        private BLH wgs84;
        private XYH sk42;
        private XYH usk2000ZoneBased;
        private XYH usk2000CmBased;
        private double magneticDeclination;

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

        public CoordinateDetector.CoordinateFormat getDetectedFormat() {
            return detectedFormat;
        }

        public void setDetectedFormat(CoordinateDetector.CoordinateFormat detectedFormat) {
            this.detectedFormat = detectedFormat;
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
