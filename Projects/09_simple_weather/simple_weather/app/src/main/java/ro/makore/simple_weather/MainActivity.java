package ro.makore.simple_weather;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import ro.makore.simple_weather.api.WeatherAPI;
import ro.makore.simple_weather.databinding.ActivityMainBinding;
import ro.makore.simple_weather.databinding.DialogAddCityBinding;
import ro.makore.simple_weather.model.DailyWeatherItem;
import ro.makore.simple_weather.ui.DailyWeatherAdapter;

/**
 * Main screen: city selection (persisted list), GPS-based initial city with a timeout fallback,
 * and the daily forecast list. Network and geocoding work runs on a small thread pool, and every
 * asynchronous result is checked against a request or session counter so that stale results are ignored.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "SimpleWeather";
    private static final String PREFS_NAME = "weather_prefs";
    private static final String KEY_CITIES = "cities";
    private static final String KEY_CURRENT_CITY = "current_city";
    private static final String DEFAULT_CITY = "Bucharest";

    private static final long LAST_LOCATION_TIMEOUT_MS = 10_000L;
    private static final long FRESH_LOCATION_TIMEOUT_MS = 8_000L;
    private static final long VALIDATION_DEBOUNCE_MS = 600L;

    private ActivityMainBinding binding;
    private DailyWeatherAdapter weatherAdapter;
    private ArrayAdapter<String> cityAdapter;
    private String currentCity;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService networkExecutor = Executors.newFixedThreadPool(3);

    // Forecast requests: only the result carrying the latest id is displayed.
    private int weatherRequestId;
    private Future<?> weatherTask;

    // Location: every attempt owns a session id, and callbacks of older sessions are ignored.
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback freshLocationCallback;
    private int locationSession;
    private final Runnable gpsTimeoutRunnable = this::onGpsTimeout;

    // Add-city dialog validation (debounced).
    private int validationToken;
    private Runnable pendingValidation;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), this::onPermissionResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        weatherAdapter = new DailyWeatherAdapter(this::openDetail);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(weatherAdapter);

        loadCities();
        setupCitySpinner();

        binding.btnRefresh.setOnClickListener(v -> loadWeather(currentCity));
        binding.btnAddCity.setOnClickListener(v -> showAddCityDialog());
        binding.fabQuit.setOnClickListener(v -> finishAffinity());

        // The forecast is loaded when the GPS flow completes, or from the fallback city.
        startLocationFlow();
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        endLocationSession();
        weatherRequestId++;
        validationToken++;
        networkExecutor.shutdownNow();
        super.onDestroy();
    }

    // ---------- Cities (persistence and spinner) ----------

    private void loadCities() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        List<String> saved = null;
        String json = prefs.getString(KEY_CITIES, null);
        if (json != null) {
            try {
                saved = new Gson().fromJson(json, new TypeToken<List<String>>() {}.getType());
            } catch (JsonSyntaxException e) {
                Log.w(TAG, "Stored city list is invalid, using the default", e);
            }
        }

        List<String> cities = saved != null ? new ArrayList<>(saved) : new ArrayList<>();
        if (cities.isEmpty()) {
            cities.add(DEFAULT_CITY);
        }

        cityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, cities);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        currentCity = prefs.getString(KEY_CURRENT_CITY, cities.get(0));
    }

    private void saveCities() {
        List<String> cities = new ArrayList<>();
        for (int i = 0; i < cityAdapter.getCount(); i++) {
            cities.add(cityAdapter.getItem(i));
        }
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                .putString(KEY_CITIES, new Gson().toJson(cities))
                .putString(KEY_CURRENT_CITY, currentCity)
                .apply();
    }

    private void setupCitySpinner() {
        binding.citySpinner.setAdapter(cityAdapter);
        selectCityInSpinner(currentCity);

        binding.citySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = cityAdapter.getItem(position);
                if (selected != null && !selected.equals(currentCity)) {
                    currentCity = selected;
                    saveCities();
                    loadWeather(currentCity);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private int indexOfCity(String city) {
        for (int i = 0; i < cityAdapter.getCount(); i++) {
            if (city.equalsIgnoreCase(cityAdapter.getItem(i))) {
                return i;
            }
        }
        return -1;
    }

    private void selectCityInSpinner(String city) {
        int position = indexOfCity(city);
        if (position >= 0) {
            binding.citySpinner.setSelection(position);
        }
    }

    /** Makes the city current (adding it to the list when absent) and loads its forecast. */
    private void switchToCity(String city, boolean insertFirst) {
        int existing = indexOfCity(city);
        if (existing >= 0) {
            city = cityAdapter.getItem(existing);
        }
        currentCity = city;
        if (existing < 0) {
            if (insertFirst) {
                cityAdapter.insert(city, 0);
            } else {
                cityAdapter.add(city);
            }
        }
        saveCities();
        selectCityInSpinner(city);
        loadWeather(city);
    }

    // ---------- Add city dialog ----------

    private void showAddCityDialog() {
        DialogAddCityBinding dialogBinding = DialogAddCityBinding.inflate(getLayoutInflater());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.add_city_title)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.add_city_positive, null) // Click handler set below to keep the dialog open.
                .setNegativeButton(R.string.cancel, (d, which) -> d.cancel())
                .create();
        dialog.setOnDismissListener(d -> cancelPendingValidation());
        dialog.show();

        Button addButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        addButton.setEnabled(false);

        dialogBinding.cityInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                validateCityInput(s.toString().trim(), dialogBinding, addButton);
            }
        });

        addButton.setOnClickListener(v -> {
            String city = dialogBinding.cityInput.getText().toString().trim();
            if (!city.isEmpty() && indexOfCity(city) < 0) {
                switchToCity(city, false);
                Toast.makeText(this, getString(R.string.city_added_format, city), Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });
    }

    private void cancelPendingValidation() {
        validationToken++;
        if (pendingValidation != null) {
            mainHandler.removeCallbacks(pendingValidation);
            pendingValidation = null;
        }
    }

    private void validateCityInput(String city, DialogAddCityBinding dialogBinding, Button addButton) {
        cancelPendingValidation();
        addButton.setEnabled(false);

        if (city.isEmpty()) {
            dialogBinding.feedbackText.setText("");
            return;
        }
        if (indexOfCity(city) >= 0) {
            showFeedback(dialogBinding, R.string.city_already_in_list, R.color.status_warning);
            return;
        }
        showFeedback(dialogBinding, R.string.city_checking, R.color.status_checking);

        final int token = validationToken;
        final Context appContext = getApplicationContext();
        pendingValidation = () -> networkExecutor.execute(() -> {
            boolean found;
            try {
                WeatherAPI.fetchForecast(appContext, city);
                found = true;
            } catch (IOException | JSONException e) {
                found = false;
            }
            final boolean cityFound = found;
            runOnUiThread(() -> {
                if (token != validationToken) {
                    return;
                }
                if (cityFound) {
                    showFeedback(dialogBinding, R.string.city_found, R.color.status_ok);
                } else {
                    showFeedback(dialogBinding, R.string.city_not_found, R.color.status_error);
                }
                addButton.setEnabled(cityFound);
            });
        });
        mainHandler.postDelayed(pendingValidation, VALIDATION_DEBOUNCE_MS);
    }

    private void showFeedback(DialogAddCityBinding dialogBinding, @StringRes int text, int colorRes) {
        dialogBinding.feedbackText.setText(text);
        dialogBinding.feedbackText.setTextColor(ContextCompat.getColor(this, colorRes));
    }

    // ---------- Forecast ----------

    private void loadCurrentCity() {
        if (currentCity != null && !currentCity.isEmpty()) {
            loadWeather(currentCity);
        }
    }

    private void loadWeather(String city) {
        final int requestId = ++weatherRequestId;
        if (weatherTask != null) {
            weatherTask.cancel(true);
        }
        showStatus(R.string.loading);

        final Context appContext = getApplicationContext();
        weatherTask = networkExecutor.submit(() -> {
            try {
                String json = WeatherAPI.fetchForecast(appContext, city);
                List<DailyWeatherItem> days = WeatherAPI.parseDailyForecast(json);
                runIfCurrent(requestId, () -> showForecast(days));
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Error loading weather", e);
                runIfCurrent(requestId, () -> showError(e));
            }
        });
    }

    private void runIfCurrent(int requestId, Runnable action) {
        runOnUiThread(() -> {
            if (!isDestroyed() && requestId == weatherRequestId) {
                action.run();
            }
        });
    }

    private void showStatus(@StringRes int message) {
        binding.loadingText.setText(message);
        binding.loadingText.setVisibility(View.VISIBLE);
        binding.recyclerView.setVisibility(View.GONE);
    }

    private void showForecast(List<DailyWeatherItem> days) {
        binding.loadingText.setVisibility(View.GONE);
        binding.recyclerView.setVisibility(View.VISIBLE);
        weatherAdapter.submitList(days);
        binding.recyclerView.scrollToPosition(0);
    }

    private void showError(Exception e) {
        String message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        binding.loadingText.setText(getString(R.string.error_format, message));
        binding.loadingText.setVisibility(View.VISIBLE);
        binding.recyclerView.setVisibility(View.GONE);
        Toast.makeText(this, R.string.failed_to_load_weather, Toast.LENGTH_SHORT).show();
    }

    private void openDetail(DailyWeatherItem day) {
        if (day.items.isEmpty()) {
            return;
        }
        Intent intent = new Intent(this, WeatherDetailActivity.class);
        intent.putExtra(WeatherDetailActivity.EXTRA_WEATHER_ITEM, day.items.get(0));
        startActivity(intent);
    }

    // ---------- Location ----------

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasFineLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void startLocationFlow() {
        if (hasLocationPermission()) {
            resolveLastLocation();
        } else {
            showStatus(R.string.locating);
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void onPermissionResult(Map<String, Boolean> result) {
        boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
        if (granted) {
            Toast.makeText(this, R.string.getting_location, Toast.LENGTH_SHORT).show();
            resolveLastLocation();
        } else {
            Toast.makeText(this, R.string.location_permission_denied, Toast.LENGTH_SHORT).show();
            loadCurrentCity();
        }
    }

    /** Starts a new location session: tries the last known location first, then a fresh fix. */
    @SuppressLint("MissingPermission")
    private void resolveLastLocation() {
        endLocationSession();
        final int session = locationSession;
        armGpsTimeout(LAST_LOCATION_TIMEOUT_MS);
        showStatus(R.string.locating);

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (session != locationSession) {
                        return;
                    }
                    if (location != null) {
                        resolveCityName(location, session);
                    } else {
                        Log.w(TAG, "No last location available, requesting a fresh fix");
                        requestFreshLocation(session);
                    }
                })
                .addOnFailureListener(this, e -> {
                    if (session == locationSession) {
                        Log.e(TAG, "Failed to get location, using the current city", e);
                        fallbackToCurrentCity();
                    }
                });
    }

    @SuppressLint("MissingPermission")
    private void requestFreshLocation(int session) {
        armGpsTimeout(FRESH_LOCATION_TIMEOUT_MS);

        int priority = hasFineLocationPermission() ? Priority.PRIORITY_HIGH_ACCURACY : Priority.PRIORITY_BALANCED_POWER_ACCURACY;
        LocationRequest request = new LocationRequest.Builder(priority, 5_000L)
                .setMinUpdateIntervalMillis(2_000L)
                .setMaxUpdates(1)
                .build();

        freshLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                stopFreshLocationUpdates();
                if (session != locationSession) {
                    return;
                }
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    resolveCityName(location, session);
                } else {
                    fallbackToCurrentCity();
                }
            }
        };
        fusedLocationClient.requestLocationUpdates(request, freshLocationCallback, Looper.getMainLooper());
    }

    /** Converts the coordinates to a city name on a background thread (locality, then admin area, then country). */
    @SuppressWarnings("deprecation")
    private void resolveCityName(Location location, int session) {
        final Context appContext = getApplicationContext();
        networkExecutor.execute(() -> {
            String cityName = null;
            try {
                if (Geocoder.isPresent()) {
                    List<Address> addresses = new Geocoder(appContext, Locale.getDefault())
                            .getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        Address address = addresses.get(0);
                        cityName = firstNonEmpty(address.getLocality(), address.getAdminArea(), address.getCountryName());
                    }
                }
            } catch (IOException e) {
                Log.e(TAG, "Geocoding error", e);
            }

            final String resolved = cityName;
            runOnUiThread(() -> {
                if (isDestroyed() || session != locationSession) {
                    return;
                }
                if (resolved == null) {
                    Log.w(TAG, "Could not determine a city name, using the current city");
                    fallbackToCurrentCity();
                } else {
                    endLocationSession();
                    switchToCity(resolved, true);
                    Toast.makeText(this, getString(R.string.current_location_format, resolved), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private static String firstNonEmpty(String... values) {
        for (String value : values) {
            if (value != null && !value.isEmpty()) {
                return value;
            }
        }
        return null;
    }

    private void armGpsTimeout(long delayMs) {
        mainHandler.removeCallbacks(gpsTimeoutRunnable);
        mainHandler.postDelayed(gpsTimeoutRunnable, delayMs);
    }

    private void onGpsTimeout() {
        Log.w(TAG, "GPS timeout, using the current city");
        fallbackToCurrentCity();
    }

    private void fallbackToCurrentCity() {
        endLocationSession();
        loadCurrentCity();
    }

    /** Invalidates the running location session, cancels the timeout and removes pending location updates. */
    private void endLocationSession() {
        locationSession++;
        mainHandler.removeCallbacks(gpsTimeoutRunnable);
        stopFreshLocationUpdates();
    }

    private void stopFreshLocationUpdates() {
        if (freshLocationCallback != null) {
            fusedLocationClient.removeLocationUpdates(freshLocationCallback);
            freshLocationCallback = null;
        }
    }
}
