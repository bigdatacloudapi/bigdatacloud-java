package com.bigdatacloud.api;

import com.bigdatacloud.BigDataCloudException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Cheap client-side checks. Anything else is left to the server. */
final class Checks {
    private Checks() {}

    static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw BigDataCloudException.configuration(name + " must not be empty.");
        }
    }

    static void latitude(double latitude) {
        if (Double.isNaN(latitude) || latitude < -90 || latitude > 90) {
            throw BigDataCloudException.configuration("latitude must be between -90 and 90.");
        }
    }

    static void longitude(double longitude) {
        if (Double.isNaN(longitude) || longitude < -180 || longitude > 180) {
            throw BigDataCloudException.configuration("longitude must be between -180 and 180.");
        }
    }

    static void max(String name, Integer value, int maximum) {
        if (value != null && value > maximum) {
            throw BigDataCloudException.configuration(name + " must be at most " + maximum + ".");
        }
    }

    static void max(String name, int value, int maximum) {
        if (value > maximum) {
            throw BigDataCloudException.configuration(name + " must be at most " + maximum + ".");
        }
    }

    static void min(String name, Integer value, int minimum) {
        if (value != null && value < minimum) {
            throw BigDataCloudException.configuration(name + " must be at least " + minimum + ".");
        }
    }

    static void min(String name, int value, int minimum) {
        if (value < minimum) {
            throw BigDataCloudException.configuration(name + " must be at least " + minimum + ".");
        }
    }

    /** Omits null values. A set {@code false} or {@code 0} is sent. */
    static Map<String, String> query(Object... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalStateException("query pairs must be even");
        }
        Map<String, String> params = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            String name = (String) pairs[i];
            Object value = pairs[i + 1];
            if (value == null) {
                continue;
            }
            String text = plain(value);
            if (text.isEmpty()) {
                continue;
            }
            params.put(name, text);
        }
        return params;
    }

    /** Doubles are sent in plain decimal, never scientific notation. */
    private static String plain(Object value) {
        if (value instanceof Double number) {
            if (number.isNaN() || number.isInfinite()) {
                throw BigDataCloudException.configuration("A coordinate must be a finite number.");
            }
            return BigDecimal.valueOf(number).toPlainString();
        }
        if (value instanceof Float number) {
            if (number.isNaN() || number.isInfinite()) {
                throw BigDataCloudException.configuration("A coordinate must be a finite number.");
            }
            return BigDecimal.valueOf(number.doubleValue()).toPlainString();
        }
        return String.valueOf(value);
    }
}
