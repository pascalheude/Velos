package com.assistanceinformatiquetoulouse.velos.repo;

import android.content.Context;

import com.assistanceinformatiquetoulouse.velos.data.Radar;
import com.assistanceinformatiquetoulouse.velos.db.RadarDbHelper;

import java.util.Collections;
import java.util.List;

public final class RadarRepository {
    private volatile List<Radar> radars = Collections.emptyList();

    // REQ_APP_3.1.1_004
    public void loadFromDatabase(Context context) {
        if (!hasDatabase(context)) {
            radars = Collections.emptyList();
            return;
        }
        RadarDbHelper helper = new RadarDbHelper(context);
        try {
            radars = helper.loadAll();
        } finally {
            helper.close();
        }
    }

    public List<Radar> getRadars() {
        return radars;
    }

    public boolean hasDatabase(Context context) {
        return context.getDatabasePath(RadarDbHelper.DATABASE_NAME).exists();
    }
}
