package ro.orliko.fragment;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.util.Date;

/**
 * Găzduiește un container pentru Fragment și conduce tranzacții {@link FragmentManager}:
 * add / replace / remove. Jurnalul de pe ecran și Logcat (tag {@link #LOG_TAG}) arată
 * ciclul de viață al Fragment-ului.
 */
public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_12";

    private static final String FRAGMENT_TAG = "demo_fragment";
    private static final int CONTAINER_ID = 0x5F12C01;

    private final StringBuilder onScreenLog = new StringBuilder();
    private TextView logView;
    private ScrollView scrollView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = dp(12);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView hint = new TextView(this);
        hint.setText(
                "Add / Replace / Remove asupra Fragment-ului din container. "
                        + "Urmăriți onCreateView și onDestroyView pe ecran și în logcat (ORLIKO_12). "
                        + "Rotirea înalt ↔ lat recreează și view-ul Fragment-ului dacă e deja adăugat.");
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        root.addView(hint, marginBottom(pad / 2));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.addView(actionButton("Add", v -> addFragment()), buttonWeight());
        buttons.addView(actionButton("Replace", v -> replaceFragment()), buttonWeight());
        buttons.addView(actionButton("Remove", v -> removeFragment()), buttonWeight());
        root.addView(buttons, marginBottom(pad / 2));

        Button clearButton = new Button(this);
        clearButton.setText("Șterge jurnal");
        clearButton.setOnClickListener(v -> {
            onScreenLog.setLength(0);
            refreshOnScreenLog();
            appendLifecycleLog("UI", "jurnal șters", null);
        });
        root.addView(clearButton, marginBottom(pad / 2));

        FrameLayout container = new FrameLayout(this);
        container.setId(CONTAINER_ID);
        container.setBackgroundColor(0xFFEEEEEE);
        LinearLayout.LayoutParams containerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f);
        containerLp.bottomMargin = pad / 2;
        root.addView(container, containerLp);

        logView = new TextView(this);
        logView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setTextIsSelectable(true);

        scrollView = new ScrollView(this);
        scrollView.addView(logView);
        root.addView(
                scrollView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1.2f));

        setContentView(root);

        appendLifecycleLog("Activity", "onCreate",
                savedInstanceState != null ? "savedInstanceState prezent" : "primă creare");
        Fragment existing = getSupportFragmentManager().findFragmentByTag(FRAGMENT_TAG);
        if (existing != null) {
            appendLifecycleLog("Activity", "Fragment deja în FragmentManager",
                    existing.getClass().getSimpleName());
        }
        refreshOnScreenLog();
    }

    /** Adaugă Fragment-ul dacă containerul e gol. */
    private void addFragment() {
        FragmentManager fm = getSupportFragmentManager();
        if (fm.findFragmentByTag(FRAGMENT_TAG) != null) {
            appendLifecycleLog("UI", "Add ignorat", "Fragment deja prezent");
            return;
        }
        appendLifecycleLog("UI", "Add", "beginTransaction().add");
        fm.beginTransaction()
                .add(CONTAINER_ID, new DemoFragment(), FRAGMENT_TAG)
                .commit();
    }

    /** Înlocuiește Fragment-ul din container cu o instanță nouă (distruge view-ul vechi). */
    private void replaceFragment() {
        appendLifecycleLog("UI", "Replace", "beginTransaction().replace");
        getSupportFragmentManager()
                .beginTransaction()
                .replace(CONTAINER_ID, new DemoFragment(), FRAGMENT_TAG)
                .commit();
    }

    /** Scoate Fragment-ul din container, dacă există. */
    private void removeFragment() {
        FragmentManager fm = getSupportFragmentManager();
        Fragment existing = fm.findFragmentByTag(FRAGMENT_TAG);
        if (existing == null) {
            appendLifecycleLog("UI", "Remove ignorat", "niciun Fragment");
            return;
        }
        appendLifecycleLog("UI", "Remove", "beginTransaction().remove");
        fm.beginTransaction()
                .remove(existing)
                .commit();
    }

    /**
     * Scrie o linie în jurnalul de pe ecran și în Logcat.
     * Apelat din Activity și din {@link DemoFragment}.
     */
    void appendLifecycleLog(String source, String event, @Nullable String detail) {
        String time = DateFormat.format("HH:mm:ss", new Date()).toString();
        String line = time + "  [" + source + "] " + event
                + (detail != null && !detail.isEmpty() ? " — " + detail : "");
        Log.i(LOG_TAG, line);
        onScreenLog.append(line).append('\n');
        refreshOnScreenLog();
    }

    private void refreshOnScreenLog() {
        if (logView == null) {
            return;
        }
        logView.setText(onScreenLog.toString());
        if (scrollView != null) {
            scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
        }
    }

    private Button actionButton(String label, android.view.View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(listener);
        return button;
    }

    private static LinearLayout.LayoutParams buttonWeight() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private LinearLayout.LayoutParams marginBottom(int bottom) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = bottom;
        return lp;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
