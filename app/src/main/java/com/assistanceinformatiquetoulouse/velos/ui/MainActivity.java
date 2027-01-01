package com.assistanceinformatiquetoulouse.velos.ui;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.assistanceinformatiquetoulouse.velos.BuildConfig;
import com.assistanceinformatiquetoulouse.velos.R;
import com.assistanceinformatiquetoulouse.velos.VelosApplication;
import com.assistanceinformatiquetoulouse.velos.data.Radar;
import com.assistanceinformatiquetoulouse.velos.db.CsvImporter;
import com.assistanceinformatiquetoulouse.velos.db.RadarDbHelper;
import com.assistanceinformatiquetoulouse.velos.repo.RadarRepository;
import com.assistanceinformatiquetoulouse.velos.service.DetectionService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int REQUEST_IMPORT = 1;
    private static final int REQUEST_LOCATION = 2;
    private static final int REQUEST_BACKGROUND_LOCATION = 3;
    private static final String CSV_PREFS = "velos_csv_metadata";
    private static final String CSV_DATE = "csv_date";
    private static final String CSV_VERSION = "csv_version";

    private TextView copyright;
    private TextView email;
    private TextView giturl;
    private TextView radarFile;
    private LinearLayout telemetryContainer;
    private TextView positionCourante;
    private TextView vitesseInstantanee;
    private TextView cap;
    private TextView radarSelectionne;
    private Button importButton;
    private Button settingsButton;
    private Button startButton;
    private Button stopButton;
    private RadarRepository repository;
    private boolean importInProgress;
    private boolean restartRequired;
    private boolean detectionRequested;
    private SharedPreferences prefs;

    private final BroadcastReceiver detectionStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateButtons();
        }
    };

    private final BroadcastReceiver telemetryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!DetectionService.isRunning()) {
                return;
            }
            double latitude = intent.getDoubleExtra(DetectionService.EXTRA_LATITUDE, 0);
            double longitude = intent.getDoubleExtra(DetectionService.EXTRA_LONGITUDE, 0);
            double instantSpeed = intent.getDoubleExtra(
                    DetectionService.EXTRA_INSTANT_SPEED_KMH, 0);
            double capDegrees = intent.getDoubleExtra(DetectionService.EXTRA_CAP_DEGREES, 0);
            int selectedRadarIndex = intent.getIntExtra(
                    DetectionService.EXTRA_SELECTED_RADAR_INDEX, -1);

            positionCourante.setText(getString(R.string.position_courante) + " : "
                    + String.format(Locale.getDefault(), "%.6f, %.6f", latitude, longitude));
            vitesseInstantanee.setText(getString(R.string.vitesse_instantanee) + " : "
                    + String.format(Locale.getDefault(), "%.1f km/h", instantSpeed));
            cap.setText(getString(R.string.cap) + " : "
                    + String.format(Locale.getDefault(), "%.1f°", capDegrees));
            radarSelectionne.setText(getString(R.string.radar_selectionne) + " : "
                    + (selectedRadarIndex >= 0
                    ? String.valueOf(selectedRadarIndex)
                    : getString(R.string.no_radar_selected)));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        repository = ((VelosApplication) getApplication()).getRadarRepository();
        TextView banner = findViewById(R.id.app_banner);
        banner.setText(getString(R.string.app_banner, BuildConfig.VERSION_NAME));
        copyright = findViewById(R.id.copyright);
        copyright.setText(getString(R.string.copyright));
        email = findViewById(R.id.email);
        email.setText(getString(R.string.email));
        giturl = findViewById(R.id.giturl);
        giturl.setText(getString(R.string.giturl));
        radarFile = findViewById(R.id.radar_file);
        importButton = findViewById(R.id.import_button);
        settingsButton = findViewById(R.id.settings_button);
        startButton = findViewById(R.id.start_button);
        stopButton = findViewById(R.id.stop_button);
        telemetryContainer = findViewById(R.id.telemetry_container);
        positionCourante = findViewById(R.id.position_courante);
        vitesseInstantanee = findViewById(R.id.vitesse_instantanee);
        cap = findViewById(R.id.cap);
        radarSelectionne = findViewById(R.id.radar_selectionne);
        detectionRequested = DetectionService.isRunning();
        // REQ_APP_3.1.2_006
        importButton.setOnClickListener(view -> openCsvPicker());
        // REQ_APP_3.1.2_001
        settingsButton.setOnClickListener(view ->
                startActivity(new Intent(this, SettingsActivity.class)));
        // REQ_APP_3.1.2_002
        startButton.setOnClickListener(view -> onStartDetection());
        // REQ_APP_3.1.2_004
        stopButton.setOnClickListener(view -> stopDetection());
        prefs = getSharedPreferences(CSV_PREFS, MODE_PRIVATE);
        updateRadarFile();
        IntentFilter filter = new IntentFilter(DetectionService.ACTION_STATE_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(detectionStateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            //registerReceiver(detectionStateReceiver, filter);
            ContextCompat.registerReceiver(
                    this,
                    detectionStateReceiver,
                    new IntentFilter(DetectionService.ACTION_STATE_CHANGED),
                    ContextCompat.RECEIVER_NOT_EXPORTED
            );
        }
        ContextCompat.registerReceiver(
                this,
                telemetryReceiver,
                new IntentFilter(DetectionService.ACTION_TELEMETRY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
        updateButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateKeepScreenOn();
        updateButtons();
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(telemetryReceiver);
        unregisterReceiver(detectionStateReceiver);
        super.onDestroy();
    }

    private void updateKeepScreenOn() {
        boolean standbyDisabled = ((VelosApplication) getApplication())
                .getParameters()
                .getScreenStandby();

        if (standbyDisabled) {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    private void updateRadarFile() {
        String csvVersion = prefs.getString(CSV_VERSION, "");
        String csvDate = prefs.getString(CSV_DATE, "");

        if (!csvVersion.isEmpty() && !csvDate.isEmpty()) {
            radarFile.setVisibility(View.VISIBLE);
            radarFile.setText("Fichier radar " + csvVersion + " du " + csvDate);
        } else {
            radarFile.setVisibility(View.GONE);
        }
    }
    private void updateButtons() {
        boolean hasDatabase = repository.hasDatabase(this);
        boolean running = DetectionService.isRunning();
        if (!hasDatabase && !running) {
            // REQ_APP_3.1.1_002
            importButton.setEnabled(!importInProgress);
            settingsButton.setEnabled(false);
            startButton.setEnabled(false);
            stopButton.setEnabled(false);
        } else {
            // REQ_APP_3.1.2_003
            // REQ_APP_3.1.2_005
            importButton.setEnabled(!running && !importInProgress);
            settingsButton.setEnabled(true);
            startButton.setEnabled(!running && hasDatabase && !restartRequired && !importInProgress);
            stopButton.setEnabled(running);
        }
        boolean showTelemetry = detectionRequested && running;
        telemetryContainer.setVisibility(showTelemetry ? View.VISIBLE : View.GONE);
    }

    private void openCsvPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "text/csv", "text/plain", "application/csv", "text/comma-separated-values"
        });
        startActivityForResult(Intent.createChooser(intent, "Importer un fichier CSV"), REQUEST_IMPORT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMPORT && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            importCsv(data.getData());
        }
    }

    private void importCsv(Uri uri) {
        importInProgress = true;
        updateButtons();
        new Thread(() -> {
            try {
                List<Radar> radars = CsvImporter.read(MainActivity.this, uri);
                RadarDbHelper.replaceDatabase(MainActivity.this, radars);
                String csvDate = CsvImporter.getDate();
                String csvVersion = CsvImporter.getVersion();
                runOnUiThread(() -> {
                    prefs.edit()
                            .putString(CSV_DATE, csvDate)
                            .putString(CSV_VERSION, csvVersion)
                            .apply();
                    importInProgress = false;
                    restartRequired = true;
                    updateRadarFile();
                    Toast.makeText(MainActivity.this, R.string.import_success, Toast.LENGTH_LONG).show();
                    updateButtons();
                });
            } catch (final Exception exception) {
                runOnUiThread(() -> {
                    importInProgress = false;
                    String message = exception.getMessage() == null
                            ? getString(R.string.invalid_csv) : exception.getMessage();
                    Toast.makeText(MainActivity.this,
                            getString(R.string.import_error, message), Toast.LENGTH_LONG).show();
                    updateButtons();
                });
            }
        }).start();
    }

    // REQ_APP_3.1.2_002
    private void onStartDetection() {
        if (DetectionService.isRunning()) {
            return;
        }
        if (!repository.hasDatabase(this)) {
            Toast.makeText(this, R.string.database_missing, Toast.LENGTH_LONG).show();
            return;
        }
        if (restartRequired) {
            Toast.makeText(this, R.string.restart_message, Toast.LENGTH_LONG).show();
            return;
        }
        if (!hasFineLocation()) {
            requestLocationPermissions();
            return;
        }
        if (Build.VERSION.SDK_INT >= 29
                && checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION},
                    REQUEST_BACKGROUND_LOCATION);
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, R.string.overlay_permission_required, Toast.LENGTH_LONG).show();
            Intent overlayIntent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(overlayIntent);
            return;
        }
        startDetectionService();
    }

    private void requestLocationPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        if (Build.VERSION.SDK_INT >= 33) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        requestPermissions(permissions.toArray(new String[0]), REQUEST_LOCATION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION) {
            if (hasFineLocation()) {
                onStartDetection();
            } else {
                Toast.makeText(this, R.string.location_permission_required, Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == REQUEST_BACKGROUND_LOCATION) {
            if (checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                onStartDetection();
            } else {
                Toast.makeText(this, R.string.location_permission_required, Toast.LENGTH_LONG).show();
            }
        }
    }

    private boolean hasFineLocation() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void startDetectionService() {
        detectionRequested = true;
        Intent intent = new Intent(this, DetectionService.class);
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
        updateButtons();
    }

    // REQ_APP_3.1.2_004
    private void stopDetection() {
        detectionRequested = false;
        stopService(new Intent(this, DetectionService.class));
        updateButtons();
    }
}
