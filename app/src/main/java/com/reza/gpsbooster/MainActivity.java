package com.reza.gpsbooster;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    private boolean isRunning = false;
    private Button btnAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.parseColor("#121212")); 

        TextView tvTitle = new TextView(this);
        tvTitle.setText("REZA ENGINE v1.0");
        tvTitle.setTextSize(24);
        tvTitle.setTextColor(Color.YELLOW);
        tvTitle.setPadding(0, 0, 0, 50);
        layout.addView(tvTitle);

        btnAction = new Button(this);
        btnAction.setText("MULAI PENGUNCIAN");
        btnAction.setBackgroundColor(Color.DKGRAY);
        btnAction.setTextColor(Color.WHITE);
        btnAction.setTextSize(18);
        layout.addView(btnAction);

        setContentView(layout);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
            }, 999);
        }

        btnAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent serviceIntent = new Intent(MainActivity.this, GpsEngineService.class);
                if (!isRunning) {
                    startService(serviceIntent);
                    btnAction.setText("STOP BOOSTER");
                    btnAction.setBackgroundColor(Color.RED);
                    Toast.makeText(MainActivity.this, "Booster Aktif!", Toast.LENGTH_SHORT).show();
                    isRunning = true;
                } else {
                    stopService(serviceIntent);
                    btnAction.setText("MULAI PENGUNCIAN");
                    btnAction.setBackgroundColor(Color.DKGRAY);
                    Toast.makeText(MainActivity.this, "Booster Dimatikan.", Toast.LENGTH_SHORT).show();
                    isRunning = false;
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 999 && grantResults.length > 0 && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Aplikasi membutuhkan izin lokasi presisi!", Toast.LENGTH_LONG).show();
        }
    }
}
