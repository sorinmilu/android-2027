package ro.orliko.observabledata;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.Date;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_11";

    private ObservableLessonViewModel viewModel;
    private TextView txtScore;
    private TextView txtStatus;
    private TextView txtObserverLog;
    private final StringBuilder observerLog = new StringBuilder();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(ObservableLessonViewModel.class);

        txtScore = findViewById(R.id.txtScore);
        txtStatus = findViewById(R.id.txtStatus);
        txtObserverLog = findViewById(R.id.txtObserverLog);
        Button btnIncrement = findViewById(R.id.btnIncrement);

        viewModel.getScore().observe(this, value -> {
            int safe = value != null ? value : 0;
            txtScore.setText(getString(R.string.label_score, safe));
            appendObserverLog("score", String.valueOf(safe));
        });

        viewModel.getStatusMessage().observe(this, value -> {
            String safe = value != null ? value : "";
            txtStatus.setText(getString(R.string.label_status, safe));
            appendObserverLog("statusMessage", "\"" + safe + "\"");
        });

        btnIncrement.setOnClickListener(v -> viewModel.incrementScore());
    }

    private void appendObserverLog(String liveDataName, String value) {
        String time = DateFormat.format("HH:mm:ss", new Date()).toString();
        observerLog.append(time)
                .append("  Observer[")
                .append(liveDataName)
                .append("] -> ")
                .append(value)
                .append('\n');
        txtObserverLog.setText(observerLog);
    }
}