package com.assistanceinformatiquetoulouse.velos.params;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public final class ParameterStore {
    private static final String FILE_NAME = "velos_params.properties";
    private final File file;

    public ParameterStore(Context context) {
        file = new File(context.getFilesDir(), FILE_NAME);
    }

    // REQ_APP_4.4_001
    public AppParameters load() {
        Properties properties = new Properties();
        if (file.exists()) {
            try (FileInputStream input = new FileInputStream(file)) {
                properties.load(input);
            } catch (IOException ignored) {
                return AppParameters.defaults();
            }
        }
        AppParameters parameters = new AppParameters(
                getInt(properties, "frequencyHz", AppParameters.DEFAULT_FREQUENCY_HZ),
                getInt(properties, "warningSeconds", AppParameters.DEFAULT_WARNING_SECONDS),
                getInt(properties, "maxSpeedKmh", AppParameters.DEFAULT_MAX_SPEED_KMH),
                getInt(properties, "corridorMeters", AppParameters.DEFAULT_CORRIDOR_METERS),
                getInt(properties, "maintainSeconds", AppParameters.DEFAULT_MAINTAIN_SECONDS),
                getBoolean(properties, "standbyDisabled", true));
        return parameters.isValid() ? parameters : AppParameters.defaults();
    }

    // REQ_IA_2.2.2_002
    public void save(AppParameters parameters) throws IOException {
        if (!parameters.isValid()) {
            throw new IllegalArgumentException("Paramètres invalides");
        }
        Properties properties = new Properties();
        properties.setProperty("frequencyHz", String.valueOf(parameters.getFrequencyHz()));
        properties.setProperty("warningSeconds", String.valueOf(parameters.getWarningSeconds()));
        properties.setProperty("maxSpeedKmh", String.valueOf(parameters.getMaxSpeedKmh()));
        properties.setProperty("corridorMeters", String.valueOf(parameters.getCorridorMeters()));
        properties.setProperty("maintainSeconds", String.valueOf(parameters.getMaintainSeconds()));
        properties.setProperty("standbyDisabled", String.valueOf(parameters.getScreenStandby()));
        try (FileOutputStream output = new FileOutputStream(file)) {
            properties.store(output, null);
        }
    }

    private int getInt(Properties properties, String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private boolean getBoolean(Properties properties, String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }
}
