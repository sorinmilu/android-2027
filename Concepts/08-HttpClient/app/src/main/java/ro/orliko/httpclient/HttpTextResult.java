package ro.orliko.httpclient;

import androidx.annotation.Nullable;

/**
 * Rezultat imutabil al unei cereri HTTP text: succes sau eșec, cu metadate pentru afișare.
 */
public class HttpTextResult {

    public final boolean success;
    public final int httpCode;
    @Nullable
    public final String contentType;
    @Nullable
    public final String bodyText;
    public final long elapsedMs;
    @Nullable
    public final String summary;
    @Nullable
    public final String errorMessage;

    private HttpTextResult(
            boolean success,
            int httpCode,
            @Nullable String contentType,
            @Nullable String bodyText,
            long elapsedMs,
            @Nullable String summary,
            @Nullable String errorMessage) {
        this.success = success;
        this.httpCode = httpCode;
        this.contentType = contentType;
        this.bodyText = bodyText;
        this.elapsedMs = elapsedMs;
        this.summary = summary;
        this.errorMessage = errorMessage;
    }

    /** Răspuns HTTP reușit, cu corp text. */
    public static HttpTextResult success(
            int httpCode,
            @Nullable String contentType,
            String bodyText,
            long elapsedMs,
            String summary) {
        return new HttpTextResult(true, httpCode, contentType, bodyText, elapsedMs, summary, null);
    }

    /** Răspuns primit, dar cu cod HTTP neașteptat. */
    public static HttpTextResult failure(
            int httpCode,
            long elapsedMs,
            String summary,
            String errorMessage) {
        return new HttpTextResult(false, httpCode, null, null, elapsedMs, summary, errorMessage);
    }

    /** Eșec de rețea sau I/O înainte de un răspuns HTTP valid ({@code httpCode = -1}). */
    public static HttpTextResult ioFailure(long elapsedMs, String summary, String errorMessage) {
        return new HttpTextResult(false, -1, null, null, elapsedMs, summary, errorMessage);
    }
}
