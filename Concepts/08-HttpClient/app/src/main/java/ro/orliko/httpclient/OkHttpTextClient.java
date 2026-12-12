package ro.orliko.httpclient;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Client HTTP didactic pe OkHttp: construiește un {@link Request}, apelează {@code execute()}
 * sincron și întoarce corpul ca text. {@link #fetchTextSync()} rulează pe un fir de fundal.
 */
public class OkHttpTextClient {

    public static final String ROBOTS_TXT_URL = "https://httpbin.org/robots.txt";

    private final OkHttpClient client;
    private final String userAgent;

    public OkHttpTextClient(@NonNull String userAgent) {
        this.userAgent = userAgent;
        client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Emite GET către {@link #ROBOTS_TXT_URL} și blochează firul curent până la răspuns.
     */
    @NonNull
    public HttpTextResult fetchTextSync() {
        Request request = new Request.Builder()
                .url(ROBOTS_TXT_URL)
                .get()
                .header("Accept", "text/plain")
                .header("User-Agent", userAgent)
                .build();

        String requestSummary = "GET " + ROBOTS_TXT_URL
                + "\nAccept: text/plain"
                + "\nUser-Agent: " + userAgent;

        long start = System.nanoTime();
        try {
            // execute() blochează până la răspunsul complet.
            try (Response response = client.newCall(request).execute()) {
                long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
                int code = response.code();
                String contentType = response.header("Content-Type");

                ResponseBody body = response.body();
                String bodyText = body != null ? body.string() : "";

                String summary = requestSummary
                        + "\n---\n"
                        + "HTTP " + code + " " + response.message()
                        + (contentType != null ? "\nContent-Type: " + contentType : "")
                        + "\nDurata: " + elapsedMs + " ms"
                        + "\nLungime body: " + bodyText.length() + " caractere";

                if (!response.isSuccessful()) {
                    return HttpTextResult.failure(
                            code,
                            elapsedMs,
                            summary,
                            "Cod HTTP neașteptat: " + code);
                }

                return HttpTextResult.success(code, contentType, bodyText, elapsedMs, summary);
            }
        } catch (IOException e) {
            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            String summary = requestSummary + "\n---\nEșec înainte de răspuns valid.";
            return HttpTextResult.ioFailure(elapsedMs, summary, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
