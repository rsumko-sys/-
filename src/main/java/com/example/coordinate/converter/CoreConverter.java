package com.example.coordinate.converter;

import com.example.coordinate.model.BLH;
import com.example.coordinate.model.XYH;
import org.geotools.referencing.CRS;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;

public class CoreConverter {
    private static final Logger log = LoggerFactory.getLogger(CoreConverter.class);

    private static final String WGS84_GEO = "EPSG:4326";
    private static final String PULKOVO42_GEO = "EPSG:4284";
    private static final String UCS2000_GEO = "EPSG:5561";

    private final ConcurrentHashMap<String, CoordinateReferenceSystem> crsCache = new ConcurrentHashMap<>();

    private MathTransform wgs84ToPulkovo42;
    private MathTransform pulkovo42ToWgs84;
    private MathTransform wgs84ToUcs2000;
    private MathTransform ucs2000ToWgs84;

    public CoreConverter() throws FactoryException {
        initDatumTransforms();
        log.info("CoreConverter initialized");
    }

    private CoordinateReferenceSystem getCrs(String code) throws FactoryException {
        CoordinateReferenceSystem cached = crsCache.get(code);
        if (cached != null) {
            return cached;
        }
        CoordinateReferenceSystem crs = CRS.decode(code, true);
        crsCache.put(code, crs);
        return crs;
    }

    private void initDatumTransforms() throws FactoryException {
        CoordinateReferenceSystem wgs84Geo = getCrs(WGS84_GEO);
        CoordinateReferenceSystem pulkovo42Geo = getCrs(PULKOVO42_GEO);
        CoordinateReferenceSystem ucs2000Geo = getCrs(UCS2000_GEO);

        wgs84ToPulkovo42 = CRS.findMathTransform(wgs84Geo, pulkovo42Geo);
        pulkovo42ToWgs84 = CRS.findMathTransform(pulkovo42Geo, wgs84Geo);
        wgs84ToUcs2000 = CRS.findMathTransform(wgs84Geo, ucs2000Geo);
        ucs2000ToWgs84 = CRS.findMathTransform(ucs2000Geo, wgs84Geo);
    }

    public BLH wgs84ToPulkovo42Geo(BLH wgs84) throws TransformException {
        double[] src = {wgs84.getLongitude(), wgs84.getLatitude()};
        double[] dst = new double[2];
        wgs84ToPulkovo42.transform(src, 0, dst, 0, 1);
        return new BLH(dst[1], dst[0], wgs84.getHeight());
    }

    public BLH pulkovo42GeoToWgs84(BLH pulkovo42) throws TransformException {
        double[] src = {pulkovo42.getLongitude(), pulkovo42.getLatitude()};
        double[] dst = new double[2];
        pulkovo42ToWgs84.transform(src, 0, dst, 0, 1);
        return new BLH(dst[1], dst[0], pulkovo42.getHeight());
    }

    public BLH wgs84ToUcs2000Geo(BLH wgs84) throws TransformException {
        double[] src = {wgs84.getLongitude(), wgs84.getLatitude()};
        double[] dst = new double[2];
        wgs84ToUcs2000.transform(src, 0, dst, 0, 1);
        return new BLH(dst[1], dst[0], wgs84.getHeight());
    }

    public BLH ucs2000GeoToWgs84(BLH ucs2000) throws TransformException {
        double[] src = {ucs2000.getLongitude(), ucs2000.getLatitude()};
        double[] dst = new double[2];
        ucs2000ToWgs84.transform(src, 0, dst, 0, 1);
        return new BLH(dst[1], dst[0], ucs2000.getHeight());
    }

    public int getSk42Zone(double longitude) {
        if (longitude < 18 || longitude > 42) {
            throw new IllegalArgumentException("Longitude outside supported Ukraine range: " + longitude);
        }
        if (longitude < 24) return 4;
        if (longitude < 30) return 5;
        if (longitude < 36) return 6;
        return 7;
    }

    public int getUcs2000ZoneBasedZone(double longitude) {
        if (longitude < 18 || longitude > 42) {
            throw new IllegalArgumentException("Longitude outside supported Ukraine range: " + longitude);
        }
        if (longitude < 24) return 4;
        if (longitude < 30) return 5;
        if (longitude < 36) return 6;
        return 7;
    }

    public double getUcs2000CmBasedCentralMeridian(double longitude) {
        if (longitude < 18 || longitude > 42) {
            throw new IllegalArgumentException("Longitude outside supported Ukraine range: " + longitude);
        }
        if (longitude < 24) return 21.0;
        if (longitude < 30) return 27.0;
        if (longitude < 36) return 33.0;
        return 39.0;
    }

    private CoordinateReferenceSystem getSk42ProjectedCrs(int zone) throws FactoryException {
        if (zone < 4 || zone > 7) {
            throw new IllegalArgumentException("SK-42 supports zones 4-7 only");
        }
        return getCrs(String.format("EPSG:284%02d", zone));
    }

    private CoordinateReferenceSystem getUcs2000ZoneBasedCrs(int zone) throws FactoryException {
        if (zone < 4 || zone > 7) {
            throw new IllegalArgumentException("UCS-2000 zone-based supports zones 4-7 only");
        }
        int epsg = 5562 + (zone - 4);
        return getCrs("EPSG:" + epsg);
    }

    private CoordinateReferenceSystem getUcs2000CmBasedCrs(double centralMeridian) throws FactoryException {
        if (Math.abs(centralMeridian - 21.0) < 0.1) return getCrs("EPSG:5566");
        if (Math.abs(centralMeridian - 27.0) < 0.1) return getCrs("EPSG:5567");
        if (Math.abs(centralMeridian - 33.0) < 0.1) return getCrs("EPSG:5568");
        if (Math.abs(centralMeridian - 39.0) < 0.1) return getCrs("EPSG:5569");
        throw new IllegalArgumentException("Supported CM values: 21, 27, 33, 39");
    }

    public XYH pulkovo42GeoToSk42Proj(BLH geo, int zone) throws FactoryException, TransformException {
        MathTransform transform = CRS.findMathTransform(getCrs(PULKOVO42_GEO), getSk42ProjectedCrs(zone));
        double[] src = {geo.getLongitude(), geo.getLatitude()};
        double[] dst = new double[2];
        transform.transform(src, 0, dst, 0, 1);
        return new XYH(dst[1], dst[0], geo.getHeight(), zone);
    }

    public BLH sk42ProjToPulkovo42Geo(XYH proj) throws FactoryException, TransformException {
        if (proj.getZone() == null) {
            throw new IllegalArgumentException("SK-42 projected coordinates require zone");
        }
        MathTransform transform = CRS.findMathTransform(getSk42ProjectedCrs(proj.getZone()), getCrs(PULKOVO42_GEO));
        double[] src = {proj.getY(), proj.getX()};
        double[] dst = new double[2];
        transform.transform(src, 0, dst, 0, 1);
        return new BLH(dst[1], dst[0], proj.getHeight());
    }

    public XYH wgs84ToSk42Proj(BLH wgs84) throws FactoryException, TransformException {
        return pulkovo42GeoToSk42Proj(wgs84ToPulkovo42Geo(wgs84), getSk42Zone(wgs84.getLongitude()));
    }

    public XYH wgs84ToSk42Proj(BLH wgs84, int zone) throws FactoryException, TransformException {
        return pulkovo42GeoToSk42Proj(wgs84ToPulkovo42Geo(wgs84), zone);
    }

    public BLH sk42ProjToWgs84(XYH sk42) throws FactoryException, TransformException {
        return pulkovo42GeoToWgs84(sk42ProjToPulkovo42Geo(sk42));
    }

    public XYH ucs2000GeoToUcs2000ZoneBasedProj(BLH geo, int zone) throws FactoryException, TransformException {
        MathTransform transform = CRS.findMathTransform(getCrs(UCS2000_GEO), getUcs2000ZoneBasedCrs(zone));
        double[] src = {geo.getLongitude(), geo.getLatitude()};
        double[] dst = new double[2];
        transform.transform(src, 0, dst, 0, 1);
        return new XYH(dst[1], dst[0], geo.getHeight(), zone);
    }

    public BLH ucs2000ZoneBasedProjToUcs2000Geo(XYH proj) throws FactoryException, TransformException {
        if (proj.getZone() == null) {
            throw new IllegalArgumentException("UCS-2000 zone-based projected coordinates require zone");
        }
        MathTransform transform = CRS.findMathTransform(getUcs2000ZoneBasedCrs(proj.getZone()), getCrs(UCS2000_GEO));
        double[] src = {proj.getY(), proj.getX()};
        double[] dst = new double[2];
        transform.transform(src, 0, dst, 0, 1);
        return new BLH(dst[1], dst[0], proj.getHeight());
    }

    public XYH wgs84ToUcs2000ZoneBasedProj(BLH wgs84) throws FactoryException, TransformException {
        return ucs2000GeoToUcs2000ZoneBasedProj(wgs84ToUcs2000Geo(wgs84), getUcs2000ZoneBasedZone(wgs84.getLongitude()));
    }

    public XYH wgs84ToUcs2000ZoneBasedProj(BLH wgs84, int zone) throws FactoryException, TransformException {
        return ucs2000GeoToUcs2000ZoneBasedProj(wgs84ToUcs2000Geo(wgs84), zone);
    }

    public BLH ucs2000ZoneBasedProjToWgs84(XYH ucs2000) throws FactoryException, TransformException {
        return ucs2000GeoToWgs84(ucs2000ZoneBasedProjToUcs2000Geo(ucs2000));
    }

    public XYH ucs2000GeoToUcs2000CmBasedProj(BLH geo, double cm) throws FactoryException, TransformException {
        MathTransform transform = CRS.findMathTransform(getCrs(UCS2000_GEO), getUcs2000CmBasedCrs(cm));
        double[] src = {geo.getLongitude(), geo.getLatitude()};
        double[] dst = new double[2];
        transform.transform(src, 0, dst, 0, 1);
        return new XYH(dst[1], dst[0], geo.getHeight(), (int) cm);
    }

    public BLH ucs2000CmBasedProjToUcs2000Geo(XYH proj, double cm) throws FactoryException, TransformException {
        MathTransform transform = CRS.findMathTransform(getUcs2000CmBasedCrs(cm), getCrs(UCS2000_GEO));
        double[] src = {proj.getY(), proj.getX()};
        double[] dst = new double[2];
        transform.transform(src, 0, dst, 0, 1);
        return new BLH(dst[1], dst[0], proj.getHeight());
    }

    public XYH wgs84ToUcs2000CmBasedProj(BLH wgs84) throws FactoryException, TransformException {
        double cm = getUcs2000CmBasedCentralMeridian(wgs84.getLongitude());
        return ucs2000GeoToUcs2000CmBasedProj(wgs84ToUcs2000Geo(wgs84), cm);
    }

    public BLH ucs2000CmBasedProjToWgs84(XYH ucs2000, double cm) throws FactoryException, TransformException {
        return ucs2000GeoToWgs84(ucs2000CmBasedProjToUcs2000Geo(ucs2000, cm));
    }
}
