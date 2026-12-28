package com.assistanceinformatiquetoulouse.velos.detect;

import com.assistanceinformatiquetoulouse.velos.data.Radar;
import com.assistanceinformatiquetoulouse.velos.geo.GeoPosition;
import com.assistanceinformatiquetoulouse.velos.geo.GeoUtils;
import com.assistanceinformatiquetoulouse.velos.params.AppParameters;

import java.util.ArrayList;
import java.util.List;

public final class DetectionEngine {
    private GeoPosition previousPosition;
    private final List<Double> instantaneousSpeeds = new ArrayList<>();
    private double lastCapDegrees;

    // REQ_APP_3.1.3_006
    // REQ_APP_3.1.3_011
    public DetectionResult process(GeoPosition current, List<Radar> radars,
                                   AppParameters parameters) {
        GeoPosition prior = previousPosition;
        double instantSpeed = computeInstantSpeed(prior, current, parameters.getMaxSpeedKmh());
        updateCap(prior, current);
        previousPosition = current;
        double filteredSpeed = computeFilteredSpeed();
        double segmentLength = filteredSpeed / 3.6 * parameters.getWarningSeconds();
        Selection selection = null;
        if (segmentLength > 0) {
            selection = selectRadar(current, radars, parameters, segmentLength);
        }
        return new DetectionResult(
                selection == null ? null : selection.radar,
                selection == null ? -1 : selection.index,
                selection == null ? 0 : selection.distance,
                instantSpeed,
                filteredSpeed,
                lastCapDegrees,
                segmentLength);
    }

    // REQ_APP_3.1.3_003
    private double computeInstantSpeed(GeoPosition prior, GeoPosition current, int maxSpeedKmh) {
        double speed = 0;
        if (prior != null) {
            long elapsedMillis = current.getTimeMillis() - prior.getTimeMillis();
            if (elapsedMillis > 0) {
                double distance = GeoUtils.haversineDistanceMeters(
                        prior.getLatitude(), prior.getLongitude(),
                        current.getLatitude(), current.getLongitude());
                speed = distance / (elapsedMillis / 1000.0) * 3.6;
                if (!Double.isFinite(speed) || speed < 0) {
                    speed = 0;
                }
                speed = Math.min(speed, maxSpeedKmh);
            }
        }
        instantaneousSpeeds.add(speed);
        if (instantaneousSpeeds.size() > 2) {
            instantaneousSpeeds.remove(0);
        }
        return speed;
    }

    // REQ_APP_3.1.3_004
    private double computeFilteredSpeed() {
        double sum = 0;
        for (double speed : instantaneousSpeeds) {
            sum += speed;
        }
        return instantaneousSpeeds.isEmpty() ? 0 : sum / instantaneousSpeeds.size();
    }

    // REQ_APP_3.1.3_005
    private void updateCap(GeoPosition prior, GeoPosition current) {
        if (prior != null && !samePosition(prior, current)) {
            double cap = GeoUtils.initialBearingDegrees(prior, current);
            if (Double.isFinite(cap)) {
                lastCapDegrees = cap;
            }
        }
    }

    // REQ_APP_3.1.3_007
    // REQ_APP_3.1.3_008
    private Selection selectRadar(GeoPosition current, List<Radar> radars,
                                  AppParameters parameters, double segmentLength) {
        double bearing = Math.toRadians(lastCapDegrees);
        double endX = Math.sin(bearing) * segmentLength;
        double endY = Math.cos(bearing) * segmentLength;
        double segmentLengthSquared = endX * endX + endY * endY;
        if (segmentLengthSquared <= 0) {
            return null;
        }
        double maximumPerpendicular = parameters.getCorridorMeters() / 2.0;
        double currentLatitudeRad = Math.toRadians(current.getLatitude());
        Radar selected = null;
        int selectedIndex = -1;
        double selectedDistance = Double.MAX_VALUE;
        for (int i = 0; i < radars.size(); i++) {
            Radar radar = radars.get(i);
            double distance = GeoUtils.haversineDistanceMeters(
                    current.getLatitude(), current.getLongitude(),
                    radar.getLatitude(), radar.getLongitude());
            if (distance > segmentLength) {
                continue;
            }
            double radarX = Math.toRadians(radar.getLongitude() - current.getLongitude())
                    * GeoUtils.EARTH_RADIUS_METERS * Math.cos(currentLatitudeRad);
            double radarY = Math.toRadians(radar.getLatitude() - current.getLatitude())
                    * GeoUtils.EARTH_RADIUS_METERS;
            double projection = (radarX * endX + radarY * endY) / segmentLengthSquared;
            double projectedX = projection * endX;
            double projectedY = projection * endY;
            double perpendicular = Math.hypot(radarX - projectedX, radarY - projectedY);
            if (perpendicular > maximumPerpendicular || projection < 0 || projection > 1) {
                continue;
            }
            if (distance < selectedDistance) {
                selected = radar;
                selectedIndex = i;
                selectedDistance = distance;
            }
        }
        return selected == null ? null : new Selection(selected, selectedDistance, selectedIndex);
    }

    private boolean samePosition(GeoPosition first, GeoPosition second) {
        return Double.compare(first.getLatitude(), second.getLatitude()) == 0
                && Double.compare(first.getLongitude(), second.getLongitude()) == 0;
    }

    private static final class Selection {
        private final Radar radar;
        private final double distance;
        private final int index;

        private Selection(Radar radar, double distance, int index) {
            this.radar = radar;
            this.distance = distance;
            this.index = index;
        }
    }
}
