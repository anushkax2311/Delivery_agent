package com.deliveryagent.enduser.service;

import org.springframework.stereotype.Component;

/**
 * Haversine-formula distance calculator + simple ETA estimator.
 *
 * For production, swap the ETA logic with a routing API
 * (e.g., Google Maps Distance Matrix, HERE, or OSRM).
 */
@Component
public class EtaCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;
    /** Assumed average delivery speed in km/h */
    private static final double AVG_SPEED_KMH = 30.0;

    /**
     * Straight-line distance between two GPS coordinates in kilometres.
     */
    public double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1))
                 * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Returns estimated travel time in minutes given a distance in km.
     */
    public long estimatedMinutes(double distanceKm) {
        return Math.round((distanceKm / AVG_SPEED_KMH) * 60);
    }
}
