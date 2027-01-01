package com.assistanceinformatiquetoulouse.velos.db;

import android.content.Context;
import android.net.Uri;

import com.assistanceinformatiquetoulouse.velos.data.Radar;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class CsvImporter {
    private static volatile String date = "";
    private static volatile String version = "";
    private CsvImporter() {
    }

    public static String getDate() {
        return date;
    }

    public static String getVersion() {
        return version;
    }

    // REQ_APP_4.1_002
    // REQ_APP_4.1_003
    public static List<Radar> read(Context context, Uri uri) throws IOException, CsvImportException {
        InputStream input = context.getContentResolver().openInputStream(uri);
        if (input == null) {
            throw new IOException("Impossible de lire le fichier CSV");
        }
        String text;
        try (InputStream stream = input) {
            text = new String(readAllBytes(stream), StandardCharsets.UTF_8);
        }
        List<List<String>> rows = parse(text);
        if (rows.isEmpty()) {
            throw new CsvImportException("format CSV invalide");
        }
        List<Radar> radars = new ArrayList<>();
        for (int rowIndex = 1; rowIndex < rows.size(); rowIndex++) {
            List<String> row = rows.get(rowIndex);
            if (isBlank(row)) {
                continue;
            }
            if (row.size() != 6) {
                throw new CsvImportException("format CSV invalide");
            }
            String latitudeText = row.get(0).trim();
            String longitudeText = row.get(1).trim();
            String typeText = row.get(2).trim();
            String emplacement = row.get(3);
            String sens = row.get(4);
            String vitesseText = row.get(5).trim();
            if (latitudeText.isEmpty() || longitudeText.isEmpty() || typeText.isEmpty()
                    || emplacement.trim().isEmpty()) {
                throw new CsvImportException("champ vide");
            }
            try {
                double latitude = Double.parseDouble(latitudeText);
                double longitude = Double.parseDouble(longitudeText);
                int type = Integer.parseInt(typeText);
                int vitesse = vitesseText.isEmpty() ? 0 : Integer.parseInt(vitesseText);
                if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180
                        || type < 0 || type > 13) {
                    throw new CsvImportException("format CSV invalide");
                }
                radars.add(new Radar(0, latitude, longitude, type,
                        emplacement, sens == null ? "" : sens, vitesse));
            } catch (NumberFormatException exception) {
                throw new CsvImportException("format CSV invalide");
            }
        }
        return radars;
    }

    private static void addRow(List<List<String>> rows, List<String> row) {
        if (row.isEmpty()) {
            return;
        }

        String firstValue = row.get(0).trim();

        if (firstValue.startsWith("# Date=")) {
            date = firstValue.substring("# Date=".length()).trim();
            return;
        }

        if (firstValue.startsWith("# Version=")) {
            version = firstValue.substring("# Version=".length()).trim();
            return;
        }

        rows.add(row);
    }

    private static List<List<String>> parse(String text) throws CsvImportException {
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        date = "";
        version = "";
        for (int i = 0; i < normalized.length(); i++) {
            char current = normalized.charAt(i);
            if (inQuotes) {
                if (current == '"') {
                    if (i + 1 < normalized.length() && normalized.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(current);
                }
            } else if (current == '"' && field.length() == 0) {
                inQuotes = true;
            } else if (current == ',') {
                row.add(field.toString());
                field.setLength(0);
            } else if (current == '\n') {
                row.add(field.toString());
                //rows.add(row);
                addRow(rows, row);
                row = new ArrayList<>();
                field.setLength(0);
            } else {
                field.append(current);
            }
        }
        if (inQuotes) {
            throw new CsvImportException("format CSV invalide");
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            //rows.add(row);
            addRow(rows, row);
        }
        return rows;
    }

    private static boolean isBlank(List<String> row) {
        for (String field : row) {
            if (!field.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static byte[] readAllBytes(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = input.read(buffer)) != -1) {
            output.write(buffer, 0, count);
        }
        return output.toByteArray();
    }
}
