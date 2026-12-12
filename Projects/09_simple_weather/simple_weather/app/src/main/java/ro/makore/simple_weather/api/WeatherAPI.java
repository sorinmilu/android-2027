package ro.makore.simple_weather.api;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import ro.makore.simple_weather.model.DailyWeatherItem;
import ro.makore.simple_weather.model.WeatherItem;

/**
 * Access to the OpenWeather service: downloads the forecast and converts the JSON response
 * into model objects. The methods perform blocking I/O and belong on a background thread.
 */
public final class WeatherAPI {

    private static final String TAG = "WeatherAPI";
    private static final String API_BASE_URL = "https://api.openweathermap.org/data/2.5/forecast";
    private static final String ICON_URL_FORMAT = "https://openweathermap.org/img/wn/%s@2x.png";
    private static final String API_KEY_ASSET = "api_key.json";

    /** Shared instance: the OkHttp connection pool is reused across requests. */
    private static final OkHttpClient CLIENT = new OkHttpClient();

    private WeatherAPI() {
    }

    /**
     * Downloads the five-day forecast for the given city.
     *
     * @return the JSON response body
     * @throws IOException   when the API key is not configured, the network fails or the server reports an error
     * @throws JSONException when {@code api_key.json} is malformed
     */
    public static String fetchForecast(Context context, String cityName) throws IOException, JSONException {
        String apiKey = readApiKey(context);

        HttpUrl baseUrl = HttpUrl.get(API_BASE_URL);
        HttpUrl url = baseUrl.newBuilder()
                .addQueryParameter("q", cityName)
                .addQueryParameter("appid", apiKey)
                .addQueryParameter("units", "metric")
                .build();

        Log.d(TAG, "Fetching forecast for: " + cityName);

        Request request = new Request.Builder().url(url).get().build();

        try (Response response = CLIENT.newCall(request).execute();
             ResponseBody responseBody = response.body()) {
            if (responseBody == null) {
                throw new IOException("Empty response body (HTTP " + response.code() + ")");
            }
            String body = responseBody.string();
            if (!response.isSuccessful()) {
                String errorMessage = "Unknown error";
                try {
                    errorMessage = new JSONObject(body).optString("message", errorMessage);
                } catch (JSONException ignored) {
                    // The generic message remains when the error body is not JSON.
                }
                throw new IOException("API Error: " + errorMessage + " (Code: " + response.code() + ")");
            }
            return body;
        }
    }

    /**
     * Converts the JSON response into a chronologically ordered list of days.
     * Entries are grouped by local calendar date.
     */
    public static List<DailyWeatherItem> parseDailyForecast(String json) throws JSONException {
        JSONObject root = new JSONObject(json);

        JSONObject city = root.getJSONObject("city");
        String cityName = city.getString("name");
        String country = city.optString("country", "");

        JSONArray list = root.getJSONArray("list");

        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.US);
        SimpleDateFormat displayFormat = new SimpleDateFormat("EEE, MMM dd", Locale.US);

        Map<String, DailyWeatherItem> days = new LinkedHashMap<>();

        for (int i = 0; i < list.length(); i++) {
            JSONObject entry = list.getJSONObject(i);

            Date date = new Date(entry.getLong("dt") * 1000L);
            String dayKey = dayFormat.format(date);
            String displayDate = displayFormat.format(date);

            JSONObject main = entry.getJSONObject("main");

            String description = "";
            String icon = "";
            JSONArray weatherArray = entry.optJSONArray("weather");
            if (weatherArray != null && weatherArray.length() > 0) {
                JSONObject weather = weatherArray.getJSONObject(0);
                description = weather.optString("description", "");
                icon = weather.optString("icon", "");
            }

            JSONObject wind = entry.optJSONObject("wind");

            WeatherItem item = new WeatherItem();
            item.cityName = cityName;
            item.country = country;
            item.description = description;
            item.iconUrl = icon.isEmpty() ? "" : String.format(Locale.US, ICON_URL_FORMAT, icon);
            item.temperature = main.getDouble("temp");
            item.feelsLike = main.getDouble("feels_like");
            item.humidity = main.getDouble("humidity");
            item.pressure = main.getDouble("pressure");
            item.windSpeed = wind != null ? wind.optDouble("speed", 0) : 0;
            item.visibility = entry.optDouble("visibility", 0) / 1000.0;
            item.dateTime = displayDate + " " + timeFormat.format(date);

            DailyWeatherItem day = days.get(dayKey);
            if (day == null) {
                day = new DailyWeatherItem(displayDate);
                days.put(dayKey, day);
            }
            day.items.add(item);
        }

        List<DailyWeatherItem> result = new ArrayList<>(days.values());
        for (DailyWeatherItem day : result) {
            day.calculateStatistics();
        }
        return result;
    }

    private static String readApiKey(Context context) throws IOException, JSONException {
        String content = readAsset(context, API_KEY_ASSET);
        String apiKey = new JSONObject(content).optString("apiKey", "").trim();

        if (apiKey.isEmpty()
                || "your_openweathermap_api_key_here".equals(apiKey)
                || "your_api_key_here".equals(apiKey)) {
            throw new IOException("API key not configured. Copy api_key.json.example to app/src/main/assets/api_key.json");
        }
        return apiKey;
    }

    private static String readAsset(Context context, String fileName) throws IOException {
        try (InputStream is = context.getAssets().open(fileName)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int read;
            while ((read = is.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            String content = new String(out.toByteArray(), StandardCharsets.UTF_8);
            if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
                content = content.substring(1);
            }
            return content;
        }
    }
}
