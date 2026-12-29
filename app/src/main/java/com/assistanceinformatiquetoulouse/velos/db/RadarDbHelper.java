package com.assistanceinformatiquetoulouse.velos.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.assistanceinformatiquetoulouse.velos.data.Radar;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class RadarDbHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "velos_radars.db";
    private static final String TABLE_NAME = "radars";
    private static final int DATABASE_VERSION = 1;
    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "latitude REAL NOT NULL, "
            + "longitude REAL NOT NULL, "
            + "type INTEGER NOT NULL, "
            + "emplacement TEXT NOT NULL, "
            + "sens TEXT NOT NULL, "
            + "vitesse INTEGER NOT NULL)";

    public RadarDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // REQ_APP_3.1.1_004
    public List<Radar> loadAll() {
        List<Radar> radars = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_NAME,
                new String[]{"id", "latitude", "longitude", "type", "emplacement", "sens", "vitesse"},
                null, null, null, null, "id ASC")) {
            while (cursor.moveToNext()) {
                radars.add(new Radar(
                        cursor.getLong(0),
                        cursor.getDouble(1),
                        cursor.getDouble(2),
                        cursor.getInt(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getInt(6)));
            }
        }
        return radars;
    }

    // REQ_APP_3.1.2_006
    // REQ_APP_4.1_001
    public static void replaceDatabase(Context context, List<Radar> radars) throws IOException {
        File target = context.getDatabasePath(DATABASE_NAME);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Impossible de créer le répertoire de base de données");
        }
        File temporary = new File(parent, DATABASE_NAME + ".tmp");
        File backup = new File(parent, DATABASE_NAME + ".bak");
        if (temporary.exists() && !temporary.delete()) {
            throw new IOException("Impossible de nettoyer le fichier temporaire");
        }
        if (backup.exists() && !backup.delete()) {
            throw new IOException("Impossible de nettoyer la sauvegarde");
        }
        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openOrCreateDatabase(temporary.getAbsolutePath(), null);
            db.execSQL(CREATE_TABLE);
            db.setVersion(DATABASE_VERSION);
            db.beginTransaction();
            for (Radar radar : radars) {
                ContentValues values = new ContentValues();
                values.put("latitude", radar.getLatitude());
                values.put("longitude", radar.getLongitude());
                values.put("type", radar.getType());
                values.put("emplacement", radar.getEmplacement());
                values.put("sens", radar.getSens());
                values.put("vitesse", radar.getVitesse());
                db.insertOrThrow(TABLE_NAME, null, values);
            }
            db.setTransactionSuccessful();
            db.endTransaction();
            db.close();
            db = null;
            if (target.exists() && !target.renameTo(backup)) {
                throw new IOException("Impossible de sauvegarder l’ancienne base");
            }
            if (!temporary.renameTo(target)) {
                if (backup.exists()) {
                    backup.renameTo(target);
                }
                throw new IOException("Impossible de remplacer la base");
            }
            if (backup.exists()) {
                backup.delete();
            }
            deleteSidecars(target);
        } catch (IOException exception) {
            if (db != null) {
                db.close();
            }
            if (temporary.exists()) {
                temporary.delete();
            }
            throw exception;
        } catch (RuntimeException exception) {
            if (db != null) {
                db.close();
            }
            if (temporary.exists()) {
                temporary.delete();
            }
            throw new IOException("Échec de l’importation SQLite", exception);
        }
    }

    private static void deleteSidecars(File database) {
        String path = database.getAbsolutePath();
        new File(path + "-wal").delete();
        new File(path + "-shm").delete();
        new File(path + "-journal").delete();
    }
}
