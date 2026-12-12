package ro.orliko.httpclient;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Pornește cererea pe un fir de fundal și actualizează UI-ul pe firul principal.
 */
public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_08";

    private OkHttpTextClient httpClient;
    private Button btnFetch;
    private TextView txtStatus;
    private TextView txtBody;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        httpClient = new OkHttpTextClient(getString(R.string.app_name) + "/1.0-demo");

        btnFetch = findViewById(R.id.btnFetch);
        txtStatus = findViewById(R.id.txtStatus);
        txtBody = findViewById(R.id.txtBody);

        btnFetch.setOnClickListener(v -> startFetch());

        txtStatus.setText(R.string.status_idle);
    }

    /** Lansează GET pe un {@link Thread} separat; rezultatul se afișează prin {@code runOnUiThread}. */
    private void startFetch() {
        btnFetch.setEnabled(false);
        txtStatus.setText(R.string.status_loading);
        txtBody.setText("");

        // OkHttp execute() blochează; nu rulează pe firul UI.
        new Thread(() -> {
            HttpTextResult result = httpClient.fetchTextSync();
            runOnUiThread(() -> showResult(result));
        }).start();
    }

    /** Afișează sumarul și corpul (sau mesajul de eroare) pe ecran. */
    private void showResult(HttpTextResult result) {
        btnFetch.setEnabled(true);

        if (result.summary != null) {
            txtStatus.setText(result.summary);
        }

        if (result.success && result.bodyText != null) {
            txtBody.setText(result.bodyText);
        } else {
            String err = result.errorMessage != null ? result.errorMessage : "Eroare necunoscută";
            txtBody.setText(err);
        }
    }
}
