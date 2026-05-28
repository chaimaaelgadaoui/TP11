package ma.ensa.tp11;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int PERMISSION_REQUEST_CODE = 101;

    private TextView tvInfo;
    private Button btnLocate;
    private RequestQueue requestQueue;
    private final String insertApiUrl = "http://192.168.240.66/localisation/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvInfo = findViewById(R.id.tvInfo);
        btnLocate = findViewById(R.id.btnLocate);
        requestQueue = Volley.newRequestQueue(getApplicationContext());

        // Bouton DÉMARRER connecté à la logique GPS
        btnLocate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnLocate.setText("RECHERCHE...");
                btnLocate.setEnabled(false);
                if (checkPermissions()) {
                    initLocation();
                } else {
                    requestPermissions();
                }
            }
        });
    }

    private boolean checkPermissions() {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.READ_PHONE_STATE
        }, PERMISSION_REQUEST_CODE);
    }

    @SuppressLint("MissingPermission")
    private void initLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) return;

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Toast.makeText(this, "Veuillez activer le GPS pour le suivi", Toast.LENGTH_LONG).show();
            resetButton();
            return;
        }

        // Dernière position connue pour affichage immédiat
        Location lastKnownGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        Location lastKnownNetwork = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);

        Location bestLocation = lastKnownGps;
        if (bestLocation == null || (lastKnownNetwork != null && lastKnownNetwork.getTime() > bestLocation.getTime())) {
            bestLocation = lastKnownNetwork;
        }

        if (bestLocation != null) {
            updateUI(bestLocation);
            addPosition(bestLocation);
        }

        // Mises à jour en temps réel
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 60000, 150, new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                updateUI(location);
                addPosition(location);
                // Bouton passe en mode "EN DIRECT" après le premier fix
                btnLocate.setText("EN DIRECT ●");
                btnLocate.setEnabled(false);
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {
                Toast.makeText(MainActivity.this, "GPS activé", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
                Toast.makeText(MainActivity.this, "GPS désactivé", Toast.LENGTH_SHORT).show();
                resetButton();
            }

            @Override
            @Deprecated
            public void onStatusChanged(String provider, int status, Bundle extras) {
                Log.d(TAG, "Statut du fournisseur " + provider + " changé : " + status);
            }
        });
    }

    private void resetButton() {
        btnLocate.setText("DÉMARRER");
        btnLocate.setEnabled(true);
    }

    private void updateUI(Location location) {
        String info = String.format(Locale.getDefault(),
                "Latitude: %f\nLongitude: %f\nAltitude: %f\nPrécision: %.1fm",
                location.getLatitude(), location.getLongitude(),
                location.getAltitude(), location.getAccuracy());
        tvInfo.setText(info);
    }

    private void addPosition(final Location location) {
        StringRequest request = new StringRequest(Request.Method.POST, insertApiUrl,
                response -> Log.d(TAG, "Synchronisation réussie : " + response),
                error -> Log.e(TAG, "Erreur de synchronisation : " + error.toString())) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("latitude", String.valueOf(location.getLatitude()));
                params.put("longitude", String.valueOf(location.getLongitude()));
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                params.put("date_position", sdf.format(new Date()));
                params.put("imei", getDeviceIdentifier());
                return params;
            }
        };
        requestQueue.add(request);
    }

    @SuppressLint({"HardwareIds", "MissingPermission"})
    private String getDeviceIdentifier() {
        try {
            TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                String id = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ? tm.getImei() : tm.getDeviceId();
                if (id != null) return id;
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la lecture de l'identifiant matériel", e);
        }
        return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            if (grantResults.length > 0) {
                for (int result : grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        allGranted = false;
                        break;
                    }
                }
            } else {
                allGranted = false;
            }

            if (allGranted) {
                initLocation();
            } else {
                Toast.makeText(this, "Permissions refusées. L'application ne peut pas fonctionner.", Toast.LENGTH_LONG).show();
                resetButton();
            }
        }
    }
}