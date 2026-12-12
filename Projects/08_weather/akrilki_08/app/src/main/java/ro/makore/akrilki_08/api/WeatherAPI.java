package ro.makore.akrilki_08.api;

import android.content.Context;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class WeatherAPI {

    private static final String API_BASE_URL = "https://api.openweathermap.org/data/2.5/forecast";
    private static final String TAG = "WeatherAPI";
    private static final OkHttpClient client = new OkHttpClient();

    private static String readJsonFromAssets(Context context, String fileName) throws IOException {
        try (InputStream is = context.getAssets().open(fileName)) {
            byte[] buffer = new byte[is.available()];
            int bytesRead = is.read(buffer);
            if (bytesRead < 0) {
                return "";
            }
            String content = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
            if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
                content = content.substring(1);
            }
            return content;
        }
    }

    public static String fetchWeather(Context context, String cityName) throws IOException, JSONException {
        String apiKeyJson = readJsonFromAssets(context, "api_key.json");
        JSONObject apiKeyObject = new JSONObject(apiKeyJson);
        String apiKey = apiKeyObject.optString("apiKey", "").trim();

        if (apiKey.isEmpty() || "your_openweathermap_api_key_here".equals(apiKey)) {
            throw new IOException("API key not configured. Copy api_key.json.example to app/src/main/assets/api_key.json");
        }

        String encodedCityName = URLEncoder.encode(cityName, StandardCharsets.UTF_8.toString());
        String url = API_BASE_URL + "?q=" + encodedCityName + "&appid=" + apiKey + "&units=metric";

        Log.d(TAG, "Fetching weather for: " + cityName);

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute();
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
                    // Keep the generic message when the error body is not JSON.
                }
                throw new IOException("API Error: " + errorMessage + " (Code: " + response.code() + ")");
            }
            return body;
        }
    }
}
