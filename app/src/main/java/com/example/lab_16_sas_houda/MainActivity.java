package com.example.lab_16_sas_houda;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvTemps;
    private Button btnStart, btnStop;
    private ChronometreService chronometreService;
    private boolean isBound = false;
    private static final int PERMISSION_REQUEST_CODE = 101;

    // Connexion au service (Bound Service)
    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ChronometreService.LocalBinder binder = (ChronometreService.LocalBinder) service;
            chronometreService = binder.getService();
            isBound = true;

            // Met à jour l'affichage avec le temps actuel du service
            tvTemps.setText(chronometreService.formatTemps(chronometreService.getSecondes()));

            // Enregistre le callback pour mettre à jour l'UI à chaque tick
            chronometreService.setCallback(new ChronometreService.ChronoCallback() {
                @Override
                public void onTick(final int secondes) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (chronometreService != null) {
                                tvTemps.setText(chronometreService.formatTemps(secondes));
                            }
                        }
                    });
                }
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            chronometreService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTemps = findViewById(R.id.tvTemps);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAndStartService();
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopService();
            }
        });

        // Demande la permission de notification au démarrage sur Android 13+
        requestNotificationPermission();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Tente de se connecter au service s'il est déjà en cours d'exécution
        Intent intent = new Intent(this, ChronometreService.class);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void checkAndStartService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
                return; // On attend que la permission soit accordée
            }
        }
        startService();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startService();
            } else {
                Toast.makeText(this, "La permission de notification est requise pour le Chronomètre", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startService() {
        Intent intent = new Intent(this, ChronometreService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
        bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }

    private void stopService() {
        if (isBound && chronometreService != null) {
            chronometreService.setCallback(null); // Nettoie le callback
            unbindService(connection);
            isBound = false;
        }

        Intent intent = new Intent(this, ChronometreService.class);
        intent.setAction("STOP");
        // On envoie le startService avec l'action STOP pour appeler stopSelf() dans le service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }

        tvTemps.setText("00:00");
    }

    @Override
    protected void onStop() {
        if (isBound) {
            if (chronometreService != null) {
                chronometreService.setCallback(null);
            }
            unbindService(connection);
            isBound = false;
        }
        super.onStop();
    }
}