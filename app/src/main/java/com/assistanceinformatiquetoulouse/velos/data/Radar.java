package com.assistanceinformatiquetoulouse.velos.data;

public final class Radar {
    private final long id;
    private final double latitude;
    private final double longitude;
    private final int type;
    private final String emplacement;
    private final String sens;
    private final int vitesse;

    public Radar(long id, double latitude, double longitude, int type,
                 String emplacement, String sens, int vitesse) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.type = type;
        this.emplacement = emplacement;
        this.sens = sens;
        this.vitesse = vitesse;
    }

    public long getId() {
        return id;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getType() {
        return type;
    }

    public String getEmplacement() {
        return emplacement;
    }

    public String getSens() {
        return sens;
    }

    public int getVitesse() {
        return vitesse;
    }

    public boolean sameRadar(Radar other) {
        return other != null && id == other.id;
    }
}
