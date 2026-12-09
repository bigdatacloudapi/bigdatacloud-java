package com.bigdatacloud;

import com.bigdatacloud.models.GeoPoint;
import java.util.ArrayList;
import java.util.List;

/**
 * Splits a flat {@code confidenceArea} list into closed polygon rings.
 *
 * <p>The API may concatenate several polygons into one array. Do not treat the whole list as a
 * single ring.
 *
 * <pre>{@code
 * IpGeolocationWithConfidenceAreaResponse geo =
 *     client.ipGeolocation().getWithConfidenceArea(Examples.IP, "en");
 * List<List<GeoPoint>> polygons = ConfidenceAreaHelper.splitIntoPolygons(geo.confidenceArea);
 * }</pre>
 */
public final class ConfidenceAreaHelper {
    private ConfidenceAreaHelper() {}

    /**
     * Splits a flat confidence-area point list into individual polygon rings.
     *
     * @param points the raw {@code confidenceArea} list from the API
     * @return polygon rings; a closed ring repeats its first point at the end
     */
    public static List<List<GeoPoint>> splitIntoPolygons(List<GeoPoint> points) {
        List<List<GeoPoint>> polygons = new ArrayList<>();
        if (points == null || points.isEmpty()) {
            return polygons;
        }

        List<GeoPoint> current = new ArrayList<>();
        for (GeoPoint point : points) {
            if (!current.isEmpty() && samePoint(current.get(0), point)) {
                current.add(point);
                if (current.size() >= 4) {
                    polygons.add(new ArrayList<>(current));
                }
                current.clear();
                continue;
            }
            current.add(point);
        }
        if (current.size() >= 3) {
            current.add(current.get(0));
            polygons.add(current);
        }
        return polygons;
    }

    /** Returns true when the confidence area encodes more than one polygon. */
    public static boolean isMultiPolygon(List<GeoPoint> points) {
        return splitIntoPolygons(points).size() > 1;
    }

    private static boolean samePoint(GeoPoint first, GeoPoint point) {
        if (first.latitude == null
                || first.longitude == null
                || point.latitude == null
                || point.longitude == null) {
            return false;
        }
        return Math.abs(first.latitude - point.latitude) < 1e-5
                && Math.abs(first.longitude - point.longitude) < 1e-5;
    }
}
