package ro.makore.simple_weather;

import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import ro.makore.simple_weather.databinding.ActivityWeatherDetailBinding;
import ro.makore.simple_weather.model.WeatherItem;

/**
 * Shows the details of a single forecast entry received through {@link #EXTRA_WEATHER_ITEM}.
 */
public class WeatherDetailActivity extends AppCompatActivity {

    public static final String EXTRA_WEATHER_ITEM = "ro.makore.simple_weather.EXTRA_WEATHER_ITEM";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityWeatherDetailBinding binding = ActivityWeatherDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.backButton.setOnClickListener(v -> finish());

        WeatherItem item = readWeatherItem();
        if (item == null) {
            return;
        }

        binding.cityText.setText(getString(R.string.detail_city_format, item.cityName, item.country));
        binding.dateTimeText.setText(item.dateTime);
        binding.descText.setText(item.description);
        binding.tempText.setText(formatUs(R.string.detail_temperature_format, item.temperature));
        binding.feelsLikeText.setText(formatUs(R.string.detail_feels_like_format, item.feelsLike));
        binding.humidityText.setText(formatUs(R.string.detail_humidity_format, item.humidity));
        binding.pressureText.setText(formatUs(R.string.detail_pressure_format, item.pressure));
        binding.windText.setText(formatUs(R.string.detail_wind_format, item.windSpeed));
        binding.visibilityText.setText(formatUs(R.string.detail_visibility_format, item.visibility));
    }

    @SuppressWarnings("deprecation")
    private WeatherItem readWeatherItem() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getParcelableExtra(EXTRA_WEATHER_ITEM, WeatherItem.class);
        }
        return getIntent().getParcelableExtra(EXTRA_WEATHER_ITEM);
    }

    private String formatUs(int formatResId, double value) {
        return String.format(Locale.US, getString(formatResId), value);
    }
}
