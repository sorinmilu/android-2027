package ro.makore.akrilki_05.ui.geodata;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ro.makore.akrilki_05.databinding.FragmentGeodataBinding;

public class GeodataFragment extends Fragment {

    private FragmentGeodataBinding binding;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        fetchLocationAndUpdateUI();
                    } else {
                        Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentGeodataBinding.inflate(inflater, container, false);

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else {
            fetchLocationAndUpdateUI();
        }

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void fetchLocationAndUpdateUI() {
        Log.i("GeodataFragment", "Get Location here");
        FusedLocationProviderClient fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(requireActivity());

        try {
            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (binding == null) {
                    return;
                }
                if (location != null) {
                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();
                    float accuracy = location.getAccuracy();
                    float speed = location.getSpeed();
                    float bearing = location.getBearing();
                    long time = location.getTime();
                    String provider = location.getProvider();
                    float altitude = (float) location.getAltitude();

                    Date date = new Date(time);
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    String formattedTime = formatter.format(date);

                    binding.tvLatitude.setText("Latitude: " + latitude);
                    binding.tvLongitude.setText("Longitude: " + longitude);
                    binding.tvAccuracy.setText("Accuracy: " + accuracy);
                    binding.tvAltitude.setText("Altitude: " + altitude);
                    binding.tvSpeed.setText("Speed: " + speed);
                    binding.tvBearing.setText("Bearing: " + bearing);
                    binding.tvProvider.setText("Provider: " + provider);
                    binding.tvTime.setText("Time: " + formattedTime);
                } else {
                    Toast.makeText(requireContext(), "Unable to get location", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (SecurityException e) {
            Log.e("GeodataFragment", "Error getting location", e);
        }
    }
}
