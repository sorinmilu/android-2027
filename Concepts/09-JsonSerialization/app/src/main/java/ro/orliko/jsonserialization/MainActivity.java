package ro.orliko.jsonserialization;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Încarcă {@code res/raw/sample.json} și afișează raportul din {@link JsonSerializationLab}.
 */
public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_09";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView txtReport = findViewById(R.id.txtReport);

        try {
            String jsonText = readRawText(R.raw.sample);
            txtReport.setText(JsonSerializationLab.runLab(jsonText));
        } catch (IOException e) {
            txtReport.setText(getString(R.string.report_error_read, e.getMessage()));
        }
    }

    /** Citește integral o resursă {@code raw} ca text UTF-8. */
    private String readRawText(int rawId) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (InputStream in = getResources().openRawResource(rawId);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
