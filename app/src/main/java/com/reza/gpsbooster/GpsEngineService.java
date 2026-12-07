package com.reza.gpsbooster;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.OnNmeaMessageListener;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.PowerManager;
import androidx.core.app.NotificationCompat;

public class GpsEngineService extends Service implements LocationListener {

    private LocationManager locationManager;
    private PowerManager.WakeLock wakeLock;
    private static final String CHANNEL_ID = "RezaGpsChannel";
    private boolean isDriverAppStarted = false;

    @Override
    public void onCreate() {
        super.onCreate();
        
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null) {
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "RezaGps::EngineWake");
            wakeLock.acquire();
        }

        createNotificationChannel();
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Reza Service Running")
                .setContentText("Mengunci koordinat maps secara presisi...")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setOngoing(true)
                .build();

        startForeground(99, notification);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        initGpsEngine();
    }

    private void initGpsEngine() {
        try {
            if (locationManager != null) {
                // Memaksa update lokasi setiap 0.5 detik dari satelit (Sangat Agresif)
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500, 0, this);
                // Jaringan BTS sebagai backup instan agar peta tidak rontok
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 500, 0, this);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    locationManager.addNmeaListener(new OnNmeaMessageListener() {
                        @Override
                        public void onNmeaMessage(String message, long timestamp) {
                            // Menarik data mentah satelit tanpa henti agar modul GPS selalu panas
                        }
                    }, null);
                }
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location != null && !isDriverAppStarted) {
            location.setAccuracy(0.1f); 
            isDriverAppStarted = true;
            
            // Otomatis membuka aplikasi Maxim Driver
            Intent intent = getPackageManager().getLaunchIntentForPackage("com.taxsee.driver");
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        }
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {}
    @Override
    public void onProviderEnabled(String provider) {}
    @Override
    public void onProviderDisabled(String provider) {}

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (locationManager != null) {
            locationManager.removeUpdates(this);
        }
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Reza Gps Engine", NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
