package ro.orliko.devicelocation;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_14";

    private FusedLocationProviderClient fusedClient;
    private TextView txtStatus;
    private TextView txtLocation;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            readLocation();
                        } else {
                            txtStatus.setText(R.string.permission_denied);
                            txtLocation.setText("");
                        }
                    });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        txtStatus = findViewById(R.id.txtStatus);
        txtLocation = findViewById(R.id.txtLocation);
        Button btnReadLocation = findViewById(R.id.btnReadLocation);

        btnReadLocation.setOnClickListener(v -> ensurePermissionAndRead());
    }

    private void ensurePermissionAndRead() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            readLocation();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void readLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            txtStatus.setText(R.string.permission_denied);
            return;
        }

        txtStatus.setText(R.string.status_loading);
        txtLocation.setText("");

        CancellationTokenSource cts = new CancellationTokenSource();
        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(current -> {
                    if (current != null) {
                        showLocation("getCurrentLocation", current);
                        return;
                    }
                    readLastLocationFallback();
                })
                .addOnFailureListener(e -> readLastLocationFallback());
    }

    private void readLastLocationFallback() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            txtStatus.setText(R.string.permission_denied);
            return;
        }

        fusedClient.getLastLocation()
                .addOnSuccessListener(last -> {
                    if (last != null) {
                        showLocation("getLastLocation (fallback)", last);
                    } else {
                        txtStatus.setText("Nici current, nici last location.");
                        txtLocation.setText(
                                "getCurrentLocation a returnat null.\n"
                                        + "getLastLocation a returnat null.\n"
                                        + "Pe emulator: setati locatia din Extended Controls.");
                    }
                })
                .addOnFailureListener(e -> {
                    txtStatus.setText("Eroare la getLastLocation.");
                    txtLocation.setText(e.getMessage());
                });
    }

    private void showLocation(String source, Location location) {
        txtStatus.setText("Sursa: " + source);
        String report = String.format(
                Locale.US,
                "latitude:  %.6f%n"
                        + "longitude: %.6f%n"
                        + "accuracy:  %.1f m%n"
                        + "provider:  %s%n"
                        + "time:      %d%n",
                location.getLatitude(),
                location.getLongitude(),
                location.hasAccuracy() ? location.getAccuracy() : -1f,
                location.getProvider() != null ? location.getProvider() : "—",
                location.getTime());
        txtLocation.setText(report);
    }
}