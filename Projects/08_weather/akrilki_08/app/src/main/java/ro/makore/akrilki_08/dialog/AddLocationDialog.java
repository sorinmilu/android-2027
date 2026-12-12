package ro.makore.akrilki_08.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.io.IOException;

import ro.makore.akrilki_08.R;
import ro.makore.akrilki_08.api.WeatherAPI;
import ro.makore.akrilki_08.databinding.DialogAddLocationBinding;
import ro.makore.akrilki_08.util.LocationManager;

public class AddLocationDialog extends Dialog {
    private static final String TAG = "AddLocationDialog";
    private static final int CHECK_DELAY_MS = 600;

    private final LocationManager locationManager;
    private final OnLocationAddedListener listener;
    private DialogAddLocationBinding binding;
    private boolean isChecking;
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingCheck;
    private boolean lastValid;
    private String lastCheckedName;
    private boolean pendingAdd;

    public interface OnLocationAddedListener {
        void onLocationAdded(String location);
    }

    public AddLocationDialog(@NonNull Context context, LocationManager locationManager,
                             OnLocationAddedListener listener) {
        super(context);
        this.locationManager = locationManager;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DialogAddLocationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.editLocationName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                final String locationName = s.toString().trim();
                if (pendingCheck != null) {
                    debounceHandler.removeCallbacks(pendingCheck);
                    pendingCheck = null;
                }

                if (locationName.isEmpty()) {
                    binding.locationStatus.setVisibility(View.GONE);
                    binding.btnAdd.setEnabled(false);
                    return;
                }

                if (locationName.length() > 2 && !isChecking) {
                    showStatus(R.string.checking_location, android.R.color.darker_gray);
                    binding.btnAdd.setEnabled(false);
                    pendingCheck = () -> {
                        String toCheck = binding.editLocationName.getText().toString().trim();
                        if (toCheck.length() > 2) {
                            checkLocationAvailability(toCheck);
                        }
                    };
                    debounceHandler.postDelayed(pendingCheck, CHECK_DELAY_MS);
                }
            }
        });

        binding.btnAdd.setOnClickListener(v -> {
            String locationName = binding.editLocationName.getText().toString().trim();
            if (locationName.isEmpty()) {
                return;
            }

            if (lastValid && locationName.equals(lastCheckedName)) {
                addLocation(locationName);
                return;
            }

            if (isChecking) {
                pendingAdd = true;
                Toast.makeText(getContext(), R.string.checking_location, Toast.LENGTH_SHORT).show();
                return;
            }

            if (pendingCheck != null) {
                debounceHandler.removeCallbacks(pendingCheck);
                pendingCheck = null;
            }
            pendingAdd = true;
            checkLocationAvailability(locationName);
        });

        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.btnAdd.setEnabled(false);
    }

    @Override
    public void dismiss() {
        if (pendingCheck != null) {
            debounceHandler.removeCallbacks(pendingCheck);
        }
        super.dismiss();
    }

    private void checkLocationAvailability(String locationName) {
        isChecking = true;
        showStatus(R.string.checking_location, android.R.color.darker_gray);
        binding.btnAdd.setEnabled(false);

        if (locationManager.hasLocation(locationName)) {
            showStatus(R.string.location_already_exists, android.R.color.holo_red_dark);
            binding.btnAdd.setEnabled(false);
            isChecking = false;
            pendingAdd = false;
            return;
        }

        new Thread(() -> {
            try {
                WeatherAPI.fetchWeather(getContext(), locationName);
                debounceHandler.post(() -> {
                    if (!isShowing()) {
                        return;
                    }
                    showStatus(R.string.location_valid, android.R.color.holo_green_dark);
                    binding.btnAdd.setEnabled(true);
                    isChecking = false;
                    lastValid = true;
                    lastCheckedName = locationName;
                    if (pendingAdd) {
                        pendingAdd = false;
                        addLocation(locationName);
                    }
                });
            } catch (IOException e) {
                String errorMsg = e.getMessage();
                debounceHandler.post(() -> {
                    if (!isShowing()) {
                        return;
                    }
                    if (errorMsg != null && (errorMsg.contains("404")
                            || errorMsg.toLowerCase().contains("not found")
                            || errorMsg.toLowerCase().contains("city not found"))) {
                        showStatus(R.string.location_not_found, android.R.color.holo_red_dark);
                    } else {
                        binding.locationStatus.setVisibility(View.VISIBLE);
                        binding.locationStatus.setText(
                                getContext().getString(R.string.error_adding_location) + ": " + errorMsg);
                        binding.locationStatus.setTextColor(
                                ContextCompat.getColor(getContext(), android.R.color.holo_red_dark));
                    }
                    binding.btnAdd.setEnabled(false);
                    isChecking = false;
                    if (pendingAdd) {
                        pendingAdd = false;
                        Toast.makeText(getContext(), R.string.location_not_found, Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error checking location", e);
                debounceHandler.post(() -> {
                    if (!isShowing()) {
                        return;
                    }
                    showStatus(R.string.error_adding_location, android.R.color.holo_red_dark);
                    binding.btnAdd.setEnabled(false);
                    isChecking = false;
                    pendingAdd = false;
                });
            }
        }).start();
    }

    private void showStatus(int messageRes, int colorRes) {
        binding.locationStatus.setVisibility(View.VISIBLE);
        binding.locationStatus.setText(messageRes);
        binding.locationStatus.setTextColor(ContextCompat.getColor(getContext(), colorRes));
    }

    private void addLocation(String locationName) {
        locationManager.addLocation(locationName);
        Toast.makeText(getContext(), R.string.location_added, Toast.LENGTH_SHORT).show();
        if (listener != null) {
            listener.onLocationAdded(locationName);
        }
        dismiss();
    }
}
