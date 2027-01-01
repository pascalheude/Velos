package com.assistanceinformatiquetoulouse.velos.params;

public final class AppParameters {
    public static final int DEFAULT_FREQUENCY_HZ = 1;
    public static final int DEFAULT_WARNING_SECONDS = 30;
    public static final int DEFAULT_MAX_SPEED_KMH = 150;
    public static final int DEFAULT_CORRIDOR_METERS = 50;
    public static final int DEFAULT_MAINTAIN_SECONDS = 2;
    public static final boolean DEFAULT_SCREEN_STANDBY = true;

    private final int frequencyHz;
    private final int warningSeconds;
    private final int maxSpeedKmh;
    private final int corridorMeters;
    private final int maintainSeconds;
    private final boolean screenStandby;

    public AppParameters(int frequencyHz, int warningSeconds, int maxSpeedKmh,
                         int corridorMeters, int maintainSeconds, boolean screenStandby) {
        this.frequencyHz = frequencyHz;
        this.warningSeconds = warningSeconds;
        this.maxSpeedKmh = maxSpeedKmh;
        this.corridorMeters = corridorMeters;
        this.maintainSeconds = maintainSeconds;
        this.screenStandby = screenStandby;
    }

    public static AppParameters defaults() {
        return new AppParameters(
                DEFAULT_FREQUENCY_HZ,
                DEFAULT_WARNING_SECONDS,
                DEFAULT_MAX_SPEED_KMH,
                DEFAULT_CORRIDOR_METERS,
                DEFAULT_MAINTAIN_SECONDS,
                DEFAULT_SCREEN_STANDBY);
    }

    public boolean isValid() {
        return frequencyHz >= 1 && frequencyHz <= 4
                && warningSeconds >= 15 && warningSeconds <= 90
                && maxSpeedKmh >= 150 && maxSpeedKmh <= 200
                && corridorMeters >= 0 && corridorMeters <= 100
                && maintainSeconds >= 0 && maintainSeconds <= 10;
    }

    public int getFrequencyHz() {
        return frequencyHz;
    }

    public int getWarningSeconds() {
        return warningSeconds;
    }

    public int getMaxSpeedKmh() {
        return maxSpeedKmh;
    }

    public int getCorridorMeters() {
        return corridorMeters;
    }

    public int getMaintainSeconds() {
        return maintainSeconds;
    }
    public boolean getScreenStandby() { return screenStandby; }
}
