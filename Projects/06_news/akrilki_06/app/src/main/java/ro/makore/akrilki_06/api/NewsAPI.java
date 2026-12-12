package ro.makore.akrilki_06.api;

import android.content.Context;
import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class NewsAPI {

    private static final String API_URL = "https://eventregistry.org/api/v1/article/getArticles";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final OkHttpClient client = new OkHttpClient();

    private static String readJsonFromAssets(Context context, String fileName) throws IOException {
        try (InputStream is = context.getAssets().open(fileName)) {
            byte[] buffer = new byte[is.available()];
            int read = is.read(buffer);
            if (read < 0) {
                return "";
            }
            return new String(buffer, 0, read, StandardCharsets.UTF_8);
        }
    }

    public static String fetchNews(Context context) throws Exception {
        String jsonBody = readJsonFromAssets(context, "request_body.json");
        String apiKeyJson = readJsonFromAssets(context, "api_key.json");

        JSONObject requestBody = new JSONObject(jsonBody);
        JSONObject apiKeyObject = new JSONObject(apiKeyJson);
        requestBody.put("apiKey", apiKeyObject.getString("apiKey"));

        RequestBody body = RequestBody.create(requestBody.toString(), JSON);
        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute();
             ResponseBody responseBody = response.body()) {
            if (!response.isSuccessful() || responseBody == null) {
                String message = "Unexpected HTTP " + response.code();
                Log.e("NewsAPI", message);
                throw new IOException(message);
            }
            return responseBody.string();
        }
    }
}
