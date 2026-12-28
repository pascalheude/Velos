package com.assistanceinformatiquetoulouse.velos.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.assistanceinformatiquetoulouse.velos.R;
import com.assistanceinformatiquetoulouse.velos.VelosApplication;
import com.assistanceinformatiquetoulouse.velos.data.Radar;
import com.assistanceinformatiquetoulouse.velos.detect.DetectionEngine;
import com.assistanceinformatiquetoulouse.velos.detect.DetectionResult;
import com.assistanceinformatiquetoulouse.velos.geo.GeoPosition;
import com.assistanceinformatiquetoulouse.velos.params.AppParameters;
import com.assistanceinformatiquetoulouse.velos.ui.RadarTypeIconView;
import com.assistanceinformatiquetoulouse.velos.ui.SpeedLimitView;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class DetectionService extends Service {
    public static final String ACTION_STATE_CHANGED =
            "com.assistanceinformatiquetoulouse.velos.action.DETECTION_STATE_CHANGED";
    public static final String ACTION_TELEMETRY_CHANGED =
            "com.assistanceinformatiquetoulouse.velos.action.TELEMETRY_CHANGED";
    public static final String EXTRA_LATITUDE = "latitude";
    public static final String EXTRA_LONGITUDE = "longitude";
    public static final String EXTRA_INSTANT_SPEED_KMH = "instant_speed_kmh";
    public static final String EXTRA_CAP_DEGREES = "cap_degrees";
    public static final String EXTRA_SELECTED_RADAR_INDEX = "selected_radar_index";
    private static final String CHANNEL_ID = "velos_detection";
    private static final int NOTIFICATION_ID = 1;
    private static volatile boolean running;

    private final DetectionEngine engine = new DetectionEngine();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private LocationManager locationManager;
    private LocationListener locationListener;
    private volatile Location latestLocation;
    private ScheduledExecutorService executor;
    private WindowManager windowManager;
    private View overlayView;
    private SpeedLimitView speedLimitView;
    private RadarTypeIconView radarTypeView;
    private TextView currentSpeedText;
    private TextView distanceText;
    private TextView sensText;
    private boolean overlayAdded;
    private Radar alertRadar;
    private long lastAlertSeenElapsed;

    public static boolean isRunning() {
        return running;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        createNotificationChannel();
        Notification notification = buildNotification();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                latestLocation = location;
            }
        };
        try {
            Location lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (lastKnown != null) {
                latestLocation = lastKnown;
            }
            // REQ_APP_3.1.3_001
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 0, 0, locationListener);
        } catch (SecurityException exception) {
            stopSelf();
            return;
        }
        scheduleDetection();
        sendStateChanged();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // REQ_APP_3.1.2_002
    private void scheduleDetection() {
        AppParameters parameters = ((VelosApplication) getApplication()).getParameters();
        long periodMillis = 1000L / parameters.getFrequencyHz();
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(this::detectCycle, 0, periodMillis, TimeUnit.MILLISECONDS);
    }

    private void detectCycle() {
        Location location = latestLocation;
        if (location == null) {
            return;
        }
        long timeMillis = location.getTime() > 0 ? location.getTime() : System.currentTimeMillis();
        GeoPosition current = new GeoPosition(
                location.getLatitude(), location.getLongitude(), timeMillis);
        mainHandler.post(() -> {
            VelosApplication application = (VelosApplication) getApplication();
            List<Radar> radars = application.getRadarRepository().getRadars();
            DetectionResult result = engine.process(
                    current, radars, application.getParameters());
            updateAlert(result);
            sendTelemetry(current, result, radars);
        });
    }

    // REQ_APP_3.1.3_009
    // REQ_APP_3.1.3_010
    private void updateAlert(DetectionResult result) {
        long now = SystemClock.elapsedRealtime();
        Radar selected = result.getSelectedRadar();
        AppParameters parameters = ((VelosApplication) getApplication()).getParameters();
        if (selected != null) {
            if (alertRadar == null || !alertRadar.sameRadar(selected)) {
                alertRadar = selected;
            }
            lastAlertSeenElapsed = now;
            showOverlay(result);
        } else if (alertRadar != null) {
            if (now - lastAlertSeenElapsed > parameters.getMaintainSeconds() * 1000L) {
                removeOverlay();
                alertRadar = null;
            } else if (overlayAdded && currentSpeedText != null) {
                currentSpeedText.setText(formatSpeed(result.getInstantSpeedKmh()));
            }
        }
    }

    private void sendTelemetry(GeoPosition current, DetectionResult result, List<Radar> radars) {
        int selectedRadarIndex = -1;
        Radar selected = result.getSelectedRadar();
        if (selected != null) {
            for (int i = 0; i < radars.size(); i++) {
                if (radars.get(i).sameRadar(selected)) {
                    selectedRadarIndex = i;
                    break;
                }
            }
        }

        Intent intent = new Intent(ACTION_TELEMETRY_CHANGED);
        intent.setPackage(getPackageName());
        intent.putExtra(EXTRA_LATITUDE, current.getLatitude());
        intent.putExtra(EXTRA_LONGITUDE, current.getLongitude());
        intent.putExtra(EXTRA_INSTANT_SPEED_KMH, result.getInstantSpeedKmh());
        intent.putExtra(EXTRA_CAP_DEGREES, result.getCapDegrees());
        intent.putExtra(EXTRA_SELECTED_RADAR_INDEX, selectedRadarIndex);
        sendBroadcast(intent);
    }

    // REQ_APP_2.2.3_002
    // REQ_APP_2.2.3_004
    private void showOverlay(DetectionResult result) {
        Radar radar = result.getSelectedRadar();
        if (radar == null) {
            return;
        }
        if (!overlayAdded) {
            addOverlay();
        }
        if (!overlayAdded) {
            return;
        }
        speedLimitView.setSpeed(radar.getVitesse());
        radarTypeView.setRadarType(radar.getType());
        currentSpeedText.setText(formatSpeed(result.getInstantSpeedKmh()));
        distanceText.setText(String.format(Locale.getDefault(), "%.0f m", result.getDistanceMeters()));
        sensText.setText(radar.getSens() == null ? "" : radar.getSens());
    }

    private void addOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            return;
        }
        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_radar, null);
        speedLimitView = overlayView.findViewById(R.id.speed_limit_view);
        radarTypeView = overlayView.findViewById(R.id.radar_type_view);
        currentSpeedText = overlayView.findViewById(R.id.current_speed_text);
        distanceText = overlayView.findViewById(R.id.distance_text);
        sensText = overlayView.findViewById(R.id.sens_text);
        int margin = Math.round(12 * getResources().getDisplayMetrics().density);
        int width = getResources().getDisplayMetrics().widthPixels - 2 * margin;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                width,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = margin;
        params.y = margin;
        windowManager.addView(overlayView, params);
        overlayAdded = true;
    }

    private void removeOverlay() {
        if (overlayAdded && overlayView != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (IllegalArgumentException ignored) {
            }
        }
        overlayAdded = false;
        overlayView = null;
        speedLimitView = null;
        radarTypeView = null;
        currentSpeedText = null;
        distanceText = null;
        sensText = null;
    }

    private String formatSpeed(double speedKmh) {
        return String.format(Locale.getDefault(), "%d km/h", (int) Math.round(speedKmh));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification buildNotification() {
        return new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_text))
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setOngoing(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build();
    }

    private void sendStateChanged() {
        Intent intent = new Intent(ACTION_STATE_CHANGED);
        intent.setPackage(getPackageName());
        sendBroadcast(intent);
    }

    @Override
    public void onDestroy() {
        running = false;
        if (executor != null) {
            executor.shutdownNow();
        }
        if (locationManager != null && locationListener != null) {
            try {
                locationManager.removeUpdates(locationListener);
            } catch (SecurityException ignored) {
            }
        }
        removeOverlay();
        stopForeground(true);
        sendStateChanged();
        super.onDestroy();
    }
}
