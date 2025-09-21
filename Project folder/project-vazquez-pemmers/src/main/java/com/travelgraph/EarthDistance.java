package com.travelgraph;

public class EarthDistance {
    private static final double EARTH_RADIUS = 6378.137; // le rayon de la terre utilisé est le rayon équatorial

    public static double Distance(Stop u, Stop v) {
        double angle = Math.cos(Math.toRadians(u.latitude)) * Math.cos(Math.toRadians(v.latitude)) * Math.cos(Math.toRadians(u.longitude - v.longitude)) + Math.sin(Math.toRadians(u.latitude)) * Math.sin(Math.toRadians(v.latitude));
        return EARTH_RADIUS * Math.acos(angle);
    }

    public static double Distance(double firstLatitude, double firstLongitude, double secondLatitude, double secondLongitude) {
        double angle = Math.cos(Math.toRadians(firstLatitude)) * Math.cos(Math.toRadians(secondLatitude)) * Math.cos(Math.toRadians(firstLongitude) - Math.toRadians(secondLongitude)) + Math.sin(Math.toRadians(firstLatitude)) * Math.sin(Math.toRadians(secondLatitude));
        return EARTH_RADIUS * Math.acos(angle);
    }

    public static double haversine(double firstLatitude, double firstLongitude, double secondLatitude, double secondLongitude) {
        double a = Math.cos(firstLatitude) * Math.cos(secondLatitude) * (0.5 - Math.cos(firstLongitude - secondLongitude)/2 ) + (0.5 - Math.cos(firstLatitude - secondLatitude)/2);
        return 2 * EARTH_RADIUS * Math.asin(Math.sqrt(a));
    }
}