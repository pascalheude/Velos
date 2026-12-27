package com.assistanceinformatiquetoulouse.velos.geo;

public final class GeoPosition {
    private final double latitude;
    private final double longitude;
    private final long timeMillis;

    public GeoPosition(double latitude, double longitude, long timeMillis) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.timeMillis = timeMillis;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public long getTimeMillis() {
        return timeMillis;
    }
}
