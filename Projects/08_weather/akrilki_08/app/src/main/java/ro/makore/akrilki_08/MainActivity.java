package ro.makore.akrilki_08;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.jakewharton.threetenabp.AndroidThreeTen;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import ro.makore.akrilki_08.adapter.DailyWeatherAdapter;
import ro.makore.akrilki_08.adapter.LocationSpinnerAdapter;
import ro.makore.akrilki_08.api.WeatherAPI;
import ro.makore.akrilki_08.databinding.ActivityMainBinding;
import ro.makore.akrilki_08.dialog.AddLocationDialog;
import ro.makore.akrilki_08.model.DailyWeatherItem;
import ro.makore.akrilki_08.parser.WeatherParser;
import ro.makore.akrilki_08.util.LocationManager;
import ro.makore.akrilki_08.util.LocationService;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "WEATHER08";
    private static final String DEFAULT_CITY = "Bucharest";
    private static final long GPS_TIMEOUT_MS = 10000L;

    private ActivityMainBinding binding;
    private DailyWeatherAdapter dailyWeatherAdapter;
    private LocationManager locationManager;
    private LocationService locationService;
    private LocationSpinnerAdapter locationAdapter;
    private String currentSelectedLocation;
    private String currentGpsLocation;
    private boolean isInitialLoad = true;
    private boolean gpsCompleted;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger weatherRequestId = new AtomicInteger();
    private Runnable gpsTimeoutRunnable;

    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), this::onPermissionsResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidThreeTen.init(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        locationManager = new LocationManager(this);
        locationService = new LocationService(this);

        setSupportActionBar(binding.appBar.toolbar);
        setupLocationSpinner();

        binding.appBar.btnAddLocation.setOnClickListener(v -> showAddLocationDialog());
        binding.fabQuit.setOnClickListener(v -> finishAffinity());
        binding.fabRefresh.setOnClickListener(v -> refreshWeatherData());

        binding.weatherRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.loadingText.setVisibility(View.VISIBLE);
        binding.loadingText.setText(R.string.getting_location);
        binding.weatherRecyclerView.setVisibility(View.GONE);

        getGpsLocationWithTimeout();
    }

    @Override
    protected void onDestroy() {
        if (gpsTimeoutRunnable != null) {
            mainHandler.removeCallbacks(gpsTimeoutRunnable);
        }
        executor.shutdownNow();
        super.onDestroy();
    }

    private void setupLocationSpinner() {
        List<String> locations = locationManager.getSavedLocations();
        currentGpsLocation = locationManager.getCurrentLocation();

        if (locations.isEmpty()) {
            locationManager.addLocation(DEFAULT_CITY);
            locations = locationManager.getSavedLocations();
        }

        locationAdapter = new LocationSpinnerAdapter(this, locations, currentGpsLocation);
        binding.appBar.locationSpinner.setAdapter(locationAdapter);

        int selectionIndex = 0;
        if (currentGpsLocation != null && locations.contains(currentGpsLocation)) {
            selectionIndex = locations.indexOf(currentGpsLocation);
        }
        currentSelectedLocation = locations.get(selectionIndex);
        binding.appBar.locationSpinner.setSelection(selectionIndex);

        binding.appBar.locationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedLocation = locationAdapter.getItem(position);
                if (selectedLocation != null && !selectedLocation.equals(currentSelectedLocation)) {
                    currentSelectedLocation = selectedLocation;
                    refreshWeatherData();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No-op.
            }
        });
    }

    private void getGpsLocationWithTimeout() {
        if (gpsTimeoutRunnable != null) {
            mainHandler.removeCallbacks(gpsTimeoutRunnable);
        }
        gpsTimeoutRunnable = () -> {
            if (!gpsCompleted) {
                Log.w(TAG, "GPS timeout - falling back to default city");
                handleGpsFailure("GPS timeout");
            }
        };
        mainHandler.postDelayed(gpsTimeoutRunnable, GPS_TIMEOUT_MS);
        getGpsLocation();
    }

    private void getGpsLocation() {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {
            requestPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
            return;
        }

        locationService.getCurrentLocationName(new LocationService.LocationCallback() {
            @Override
            public void onLocationReceived(String cityName) {
                gpsCompleted = true;
                currentGpsLocation = cityName;
                locationManager.setCurrentLocation(cityName);
                locationManager.addLocationAtFront(cityName);

                runOnUiThread(() -> {
                    List<String> locations = locationManager.getSavedLocations();
                    locationAdapter = new LocationSpinnerAdapter(MainActivity.this, locations, currentGpsLocation);
                    binding.appBar.locationSpinner.setAdapter(locationAdapter);
                    binding.appBar.locationSpinner.setSelection(0);
                    currentSelectedLocation = cityName;

                    if (isInitialLoad) {
                        isInitialLoad = false;
                        binding.loadingText.setText(getString(R.string.loading_weather_for, cityName));
                        refreshWeatherData();
                    }
                });
            }

            @Override
            public void onLocationError(String error) {
                Log.w(TAG, "GPS location error: " + error);
                handleGpsFailure(error);
            }
        });
    }

    private void onPermissionsResult(Map<String, Boolean> result) {
        boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
        if (granted) {
            getGpsLocationWithTimeout();
        } else {
            Toast.makeText(this, R.string.location_permission_denied, Toast.LENGTH_SHORT).show();
            handleGpsFailure("Permission denied");
        }
    }

    private void handleGpsFailure(String error) {
        gpsCompleted = true;

        runOnUiThread(() -> {
            if (!isInitialLoad) {
                return;
            }
            isInitialLoad = false;
            Log.i(TAG, "GPS failed (" + error + "), using default city: " + DEFAULT_CITY);

            locationManager.addLocation(DEFAULT_CITY);
            List<String> locations = locationManager.getSavedLocations();
            int defaultIndex = locations.indexOf(DEFAULT_CITY);
            if (defaultIndex < 0) {
                defaultIndex = 0;
            }

            locationAdapter = new LocationSpinnerAdapter(MainActivity.this, locations, null);
            binding.appBar.locationSpinner.setAdapter(locationAdapter);
            binding.appBar.locationSpinner.setSelection(defaultIndex);
            currentSelectedLocation = DEFAULT_CITY;

            binding.loadingText.setText(getString(R.string.loading_weather_for, DEFAULT_CITY));
            refreshWeatherData();
        });
    }

    private void showAddLocationDialog() {
        AddLocationDialog dialog = new AddLocationDialog(this, locationManager, locationName -> {
            List<String> locations = locationManager.getSavedLocations();
            locationAdapter = new LocationSpinnerAdapter(this, locations, currentGpsLocation);
            binding.appBar.locationSpinner.setAdapter(locationAdapter);

            int position = locations.indexOf(locationName);
            if (position >= 0) {
                binding.appBar.locationSpinner.setSelection(position);
                currentSelectedLocation = locationName;
                refreshWeatherData();
            }
        });
        dialog.show();
    }

    private void refreshWeatherData() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.loadingText.setVisibility(View.VISIBLE);
        binding.weatherRecyclerView.setVisibility(View.GONE);

        final String cityToFetch = currentSelectedLocation != null ? currentSelectedLocation : DEFAULT_CITY;
        final int requestId = weatherRequestId.incrementAndGet();

        executor.execute(() -> {
            try {
                String jsonResponse = WeatherAPI.fetchWeather(this, cityToFetch);
                List<DailyWeatherItem> dailyWeatherItems = WeatherParser.parseWeatherByDay(jsonResponse);
                if (dailyWeatherItems.isEmpty()) {
                    throw new IOException(getString(R.string.no_weather_found));
                }

                runOnUiThread(() -> {
                    if (requestId != weatherRequestId.get() || isFinishing()) {
                        return;
                    }
                    binding.progressBar.setVisibility(View.GONE);
                    binding.loadingText.setVisibility(View.GONE);
                    binding.weatherRecyclerView.setVisibility(View.VISIBLE);
                    binding.weatherRecyclerView.scrollToPosition(0);

                    if (dailyWeatherAdapter == null) {
                        dailyWeatherAdapter = new DailyWeatherAdapter(MainActivity.this, dailyWeatherItems);
                        binding.weatherRecyclerView.setAdapter(dailyWeatherAdapter);
                    } else {
                        dailyWeatherAdapter.updateData(dailyWeatherItems);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error fetching weather", e);
                final String errorMessage = e.getMessage() != null ? e.getMessage() : "Unknown error";
                runOnUiThread(() -> {
                    if (requestId != weatherRequestId.get() || isFinishing()) {
                        return;
                    }
                    binding.progressBar.setVisibility(View.GONE);
                    binding.loadingText.setText(getString(R.string.error_prefix, errorMessage));
                    binding.loadingText.setVisibility(View.VISIBLE);
                });
            }
        });
    }
}
