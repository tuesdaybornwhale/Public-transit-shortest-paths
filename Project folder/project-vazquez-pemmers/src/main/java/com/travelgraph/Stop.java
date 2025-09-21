package com.travelgraph;

/**
 * Stop représente un arrêt (de bus, tram, etc.) dans le réseau.
 */

public class Stop {
    public final String id;
    public final String name;
    public final double latitude;
    public final double longitude;

    public Stop(String id, String name, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = latitude;
    }
}