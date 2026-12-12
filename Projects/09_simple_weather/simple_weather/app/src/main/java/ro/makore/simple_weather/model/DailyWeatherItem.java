package ro.makore.simple_weather.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Groups the forecast entries that belong to the same calendar day and computes
 * the minimum, average and maximum temperatures of that day.
 */
public class DailyWeatherItem {

    public final String date;
    public final List<WeatherItem> items = new ArrayList<>();
    public double avgTemp;
    public double minTemp;
    public double maxTemp;

    public DailyWeatherItem(String date) {
        this.date = date;
    }

    /**
     * Recomputes the statistics of the day from the current entries.
     * The running minimum and maximum start at positive and negative infinity respectively,
     * which keeps sub-zero temperatures correct.
     */
    public void calculateStatistics() {
        if (items.isEmpty()) {
            avgTemp = 0;
            minTemp = 0;
            maxTemp = 0;
            return;
        }

        double sum = 0;
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;

        for (WeatherItem item : items) {
            sum += item.temperature;
            min = Math.min(min, item.temperature);
            max = Math.max(max, item.temperature);
        }

        avgTemp = sum / items.size();
        minTemp = min;
        maxTemp = max;
    }
}
