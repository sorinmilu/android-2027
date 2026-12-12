package ro.orliko.viewbinding;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ro.orliko.viewbinding.databinding.ActivityMainBinding;
import ro.orliko.viewbinding.databinding.ItemActionRowBinding;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_07";

    private ActivityMainBinding binding;
    private BindingDemoViewModel viewModel;

    /** Nu e in ViewModel: se pierde la recrearea Activity. */
    private int ephemeralRowCount;

    private boolean restoringNote;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(this).get(BindingDemoViewModel.class);
        viewModel.recordOnCreate();

        // Ierarhie nouă de componente View: referințele vechi la binding / View nu mai sunt valabile.
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ephemeralRowCount = 0;

        initStatsPanel();
        restorePersistentNoteField();
        wireNoteWatcher();
        wireRefreshButton();
        refreshBindingReport();
    }

    private void initStatsPanel() {
        binding.statsPanel.statsTitle.setText(R.string.stats_title);
        binding.statsPanel.statsValue.setText(getString(
                R.string.stats_value_default,
                viewModel.getRecreationCount()));
    }

    private void restorePersistentNoteField() {
        restoringNote = true;
        binding.edittextPersistentNote.setText(viewModel.getPersistentNote());
        restoringNote = false;
    }

    private void wireNoteWatcher() {
        binding.edittextPersistentNote.addTextChangedListener(new TextWatcher() {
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
                viewModel.setPersistentNote(s.toString());
                refreshBindingReport();
            }
        });
    }

    private void wireRefreshButton() {
        binding.btnRefresh.setOnClickListener(v -> {
            ephemeralRowCount++;
            addEphemeralRow(ephemeralRowCount);
            refreshBindingReport();
        });
    }

    /** Rânduri create separat prin {@code inflate}: nu sunt stocate în ViewModel; dispar la recrearea Activity. */
    private void addEphemeralRow(int index) {
        ItemActionRowBinding rowBinding = ItemActionRowBinding.inflate(
                getLayoutInflater(),
                binding.rowContainer,
                false);
        rowBinding.rowTitle.setText(getString(R.string.row_title_template, index));
        rowBinding.rowMeta.setText(R.string.row_meta);
        binding.rowContainer.addView(rowBinding.getRoot());
    }

    private void refreshBindingReport() {
        StringBuilder report = new StringBuilder();

        report.append("=== Recreare Activity / ierarhia de componente View (concept #2) ===\n");
        report.append("onCreate in aceasta instanta Activity: da\n");
        report.append("Referinta binding: instanta noua dupa inflate\n\n");

        report.append("--- Păstrate (ViewModel) — #10 extinde lectia ---\n");
        report.append("recreationCount (total treceri onCreate): ")
                .append(viewModel.getRecreationCount()).append('\n');
        report.append("persistentNote: \"")
                .append(viewModel.getPersistentNote()).append("\"\n\n");

        report.append("--- Nu sunt păstrate (doar in aceasta Activity) ---\n");
        report.append("ephemeralRowCount (buton Adauga rand): ")
                .append(ephemeralRowCount).append('\n');
        report.append("rowContainer childCount: ")
                .append(binding.rowContainer.getChildCount()).append('\n');
        report.append("(la recreare Activity: randurile dispar, ephemeralRowCount revine la 0;\n");
        report.append(" la Home / alta aplicatie: randurile raman daca procesul traieste)\n\n");

        report.append("--- View Binding (concept #7) ---\n");
        report.append("ActivityMainBinding + binding.statsPanel (include)\n");
        report.append("ItemActionRowBinding pentru randuri dinamice\n");
        report.append("Alternativa la findViewById din #6 — acelasi pas dupa recreare.\n");

        binding.bindingReport.setText(report);
    }
}