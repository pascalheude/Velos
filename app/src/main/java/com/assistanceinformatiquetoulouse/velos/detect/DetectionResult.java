package com.assistanceinformatiquetoulouse.velos.detect;

import com.assistanceinformatiquetoulouse.velos.data.Radar;

public final class DetectionResult {
    private final Radar selectedRadar;
    private final int indexSelectedRadar;
    private final double distanceMeters;
    private final double instantSpeedKmh;
    private final double filteredSpeedKmh;
    private final double capDegrees;
    private final double segmentLengthMeters;

    public DetectionResult(Radar selectedRadar, int indexSelectedRadar, double distanceMeters,
                           double instantSpeedKmh, double filteredSpeedKmh,
                           double capDegrees, double segmentLengthMeters) {
        this.selectedRadar = selectedRadar;
        this.indexSelectedRadar = indexSelectedRadar;
        this.distanceMeters = distanceMeters;
        this.instantSpeedKmh = instantSpeedKmh;
        this.filteredSpeedKmh = filteredSpeedKmh;
        this.capDegrees = capDegrees;
        this.segmentLengthMeters = segmentLengthMeters;
    }

    public Radar getSelectedRadar() {
        return selectedRadar;
    }

    public int getIndexSelectedRadar() {
        return indexSelectedRadar;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public double getInstantSpeedKmh() {
        return instantSpeedKmh;
    }

    public double getFilteredSpeedKmh() {
        return filteredSpeedKmh;
    }

    public double getCapDegrees() {
        return capDegrees;
    }

    public double getSegmentLengthMeters() {
        return segmentLengthMeters;
    }
}
