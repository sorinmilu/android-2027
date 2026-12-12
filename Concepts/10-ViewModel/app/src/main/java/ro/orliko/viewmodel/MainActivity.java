package ro.orliko.viewmodel;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_10";

    private static final String STATE_KEY_BUNDLE_TALLY = "bundleTally";

    private CounterLessonViewModel viewModel;

    /** Restaurat din savedInstanceState — nu e in ViewModel. */
    private int bundleTally;

    /** Doar in aceasta instanta Activity; se pierde la rotire. */
    private int ephemeralClicks;

    private TextView txtReport;
    private EditText edtNote;
    private Button btnVmScore;
    private Button btnBundleTally;
    private Button btnEphemeral;
    private boolean restoringNote;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(CounterLessonViewModel.class);
        viewModel.recordActivityOnCreate();

        if (savedInstanceState != null) {
            bundleTally = savedInstanceState.getInt(STATE_KEY_BUNDLE_TALLY, bundleTally);
        }

        ephemeralClicks = 0;

        txtReport = findViewById(R.id.txtReport);
        edtNote = findViewById(R.id.edtNote);
        btnVmScore = findViewById(R.id.btnVmScore);
        btnBundleTally = findViewById(R.id.btnBundleTally);
        btnEphemeral = findViewById(R.id.btnEphemeral);

        restoreNoteField();
        wireNoteWatcher();

        btnVmScore.setOnClickListener(v -> {
            viewModel.incrementScore();
            refreshReport();
        });
        btnBundleTally.setOnClickListener(v -> {
            bundleTally++;
            refreshReport();
        });
        btnEphemeral.setOnClickListener(v -> {
            ephemeralClicks++;
            refreshReport();
        });

        refreshReport();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_KEY_BUNDLE_TALLY, bundleTally);
    }

    private void restoreNoteField() {
        restoringNote = true;
        edtNote.setText(viewModel.getNote());
        restoringNote = false;
    }

    private void wireNoteWatcher() {
        edtNote.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (restoringNote) {
                    return;
                }
                viewModel.setNote(s.toString());
                refreshReport();
            }
        });
    }

    private void refreshReport() {
        StringBuilder report = new StringBuilder();

        report.append("=== Recreare Activity (concept #2) ===\n");
        report.append("onCreate rulat de ").append(viewModel.getActivityOnCreateCount())
                .append(" ori in acest ViewModel (Activity recreata, VM acelasi)\n\n");

        report.append("--- ViewModel (ViewModelProvider) ---\n");
        report.append("score: ").append(viewModel.getScore()).append('\n');
        report.append("note: \"").append(viewModel.getNote()).append("\"\n");
        report.append("supravietuieste rotirea: da\n\n");

        report.append("--- onSaveInstanceState (Bundle) ---\n");
        report.append("bundleTally: ").append(bundleTally).append('\n');
        report.append("salvat in onSaveInstanceState, restaurat in onCreate\n");
        report.append("supravietuieste rotirea: da (fara ViewModel)\n\n");

        report.append("--- Doar MainActivity ---\n");
        report.append("ephemeralClicks: ").append(ephemeralClicks).append('\n');
        report.append("supravietuieste rotirea: nu\n\n");

        report.append("Concept #11 adauga LiveData pentru actualizare automata a UI.\n");

        txtReport.setText(report);
        btnVmScore.setText(getString(R.string.btn_vm_score, viewModel.getScore()));
        btnBundleTally.setText(getString(R.string.btn_bundle_tally, bundleTally));
        btnEphemeral.setText(getString(R.string.btn_ephemeral, ephemeralClicks));
    }
}