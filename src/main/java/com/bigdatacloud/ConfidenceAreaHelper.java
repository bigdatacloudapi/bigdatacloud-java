package com.bigdatacloud;

import com.bigdatacloud.models.GeoPoint;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper for working with confidence area point arrays.
 *
 * <p>The {@code confidenceArea} field may encode multiple polygons in a flat list.
 * Do NOT treat the entire list as a single polygon ring.
 *
 * <p>Example:
 * <pre>{@code
 * IpGeolocationWithConfidenceAreaResponse geo =
 *     client.ipGeolocation().getWithConfidenceArea("1.1.1.1", "en");
 * List<List<GeoPoint>> polygons =
 *     ConfidenceAreaHelper.splitIntoPolygons(geo.confidenceArea);
 * polygons.forEach(ring -> System.out.println("Ring: " + ring.size() + " points"));
 * }</pre>
 */
public class ConfidenceAreaHelper {

    /**
     * Splits a flat confidence area point list into individual closed polygon rings.
     *
     * @param points The raw confidenceArea list from the API.
     * @return List of polygon rings, each closed (first point == last point).
     */
    public static List<List<GeoPoint>> splitIntoPolygons(List<GeoPoint> points) {
        List<List<GeoPoint>> polygons = new ArrayList<>();
        if (points == null || points.isEmpty()) return polygons;

        List<GeoPoint> current = new ArrayList<>();
        for (GeoPoint point : points) {
            if (!current.isEmpty()) {
                GeoPoint first = current.get(0);
                if (approxEqual(first.latitude, point.latitude) &&
                    approxEqual(first.longitude, point.longitude)) {
                    current.add(point);
                    if (current.size() >= 4) {
                        polygons.add(new ArrayList<>(current));
                    }
                    current.clear();
                    continue;
                }
            }
            current.add(point);
        }
        // Handle unclosed trailing polygon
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

    private static boolean approxEqual(double a, double b) {
        return Math.abs(a - b) < 1e-5;
    }
}
