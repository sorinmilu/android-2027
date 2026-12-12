package ro.makore.akrilki_08;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import java.util.Locale;

import android.graphics.drawable.Drawable;

import ro.makore.akrilki_08.databinding.ActivityWeatherDetailBinding;
import ro.makore.akrilki_08.model.WeatherItem;

public class WeatherDetailActivity extends AppCompatActivity {

    public static final String EXTRA_WEATHER_ITEM = "weather_item";

    private ActivityWeatherDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWeatherDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WeatherItem weatherItem = readWeatherItem();
        if (weatherItem != null) {
            bindWeatherItem(weatherItem);
        } else {
            binding.cityTextView.setText(R.string.no_weather_data);
            binding.descriptionTextView.setText(R.string.please_try_again);
        }

        binding.backButton.setOnClickListener(v -> finish());
    }

    @Nullable
    private WeatherItem readWeatherItem() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getParcelableExtra(EXTRA_WEATHER_ITEM, WeatherItem.class);
        }
        return getIntent().getParcelableExtra(EXTRA_WEATHER_ITEM);
    }

    private void bindWeatherItem(WeatherItem weatherItem) {
        String cityCountry = weatherItem.getCityName();
        if (weatherItem.getCountry() != null && !weatherItem.getCountry().isEmpty()) {
            cityCountry += ", " + weatherItem.getCountry();
        }
        binding.cityTextView.setText(cityCountry);
        binding.temperatureTextView.setText(
                getString(R.string.temperature_celsius, weatherItem.getTemperature()));
        binding.feelsLikeTextView.setText(
                getString(R.string.feels_like_celsius, weatherItem.getFeelsLike()));

        if (weatherItem.getDescription() != null && !weatherItem.getDescription().isEmpty()) {
            String description = weatherItem.getDescription();
            description = description.substring(0, 1).toUpperCase(Locale.ROOT) + description.substring(1);
            binding.descriptionTextView.setText(description);
        } else {
            binding.descriptionTextView.setText(R.string.no_description);
        }

        binding.humidityTextView.setText(
                getString(R.string.humidity_percent, weatherItem.getHumidity()));
        binding.pressureTextView.setText(
                getString(R.string.pressure_hpa, weatherItem.getPressure()));
        binding.windSpeedTextView.setText(
                getString(R.string.wind_speed_ms, weatherItem.getWindSpeed()));
        binding.visibilityTextView.setText(
                getString(R.string.visibility_km, weatherItem.getVisibility()));
        binding.dateTimeTextView.setText(weatherItem.getDateTime());

        if (weatherItem.getIconUrl() == null || weatherItem.getIconUrl().isEmpty()) {
            return;
        }

        Glide.with(this)
                .load(weatherItem.getIconUrl())
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                Target<Drawable> target, boolean isFirstResource) {
                        Log.e("Glide", "Image load failed", e);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model,
                                                   Target<Drawable> target, DataSource dataSource,
                                                   boolean isFirstResource) {
                        binding.weatherIconImageView.post(() -> {
                            int intrinsicWidth = resource.getIntrinsicWidth();
                            int intrinsicHeight = resource.getIntrinsicHeight();
                            int viewWidth = binding.weatherIconImageView.getWidth();
                            if (intrinsicWidth <= 0 || viewWidth <= 0) {
                                return;
                            }
                            int viewHeight = (int) ((float) intrinsicHeight / intrinsicWidth * viewWidth);
                            ViewGroup.LayoutParams params = binding.weatherIconImageView.getLayoutParams();
                            params.height = viewHeight;
                            binding.weatherIconImageView.setLayoutParams(params);
                        });
                        return false;
                    }
                })
                .into(binding.weatherIconImageView);
    }
}
