package ro.orliko.eventhandling;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.Date;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_06";

    private final StringBuilder eventLog = new StringBuilder();
    private TextView eventLogView;
    private LinearLayout panelContainer;
    private LayoutInflater layoutInflater;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        eventLogView = findViewById(R.id.eventLog);
        panelContainer = findViewById(R.id.panelContainer);
        layoutInflater = LayoutInflater.from(this);

        appendEvent("onCreate: gata de evenimente");
        setupClickDemo();
        setupLongClickDemo();
        setupCheckedDemo();
        setupTextDemo();
        setupTouchDemo();
    }

    /**
     * Apelat din XML prin {@code android:onClick} — trebuie sa fie public, void, un singur parametru View.
     */
    public void onDeclaredInXmlClick(View view) {
        appendEvent("onDeclaredInXmlClick (android:onClick pe Button din activity_main)");
    }

    private void setupClickDemo() {
        View panel = inflatePanel(R.string.panel_click_code);
        LinearLayout content = panel.findViewById(R.id.panelContent);

        Button button = new Button(this);
        button.setText(R.string.btn_click_code);
        button.setOnClickListener(v ->
                appendEvent("OnClickListener: buton apasat (creat in cod dupa inflate)"));
        content.addView(button);
    }

    private void setupLongClickDemo() {
        View panel = inflatePanel(R.string.panel_long_click);
        LinearLayout content = panel.findViewById(R.id.panelContent);

        Button button = new Button(this);
        button.setText(R.string.btn_long_click);
        // Return true = eveniment consumat; click-ul normal nu se mai declanseaza dupa long-press.
        button.setOnLongClickListener(v -> {
            appendEvent("OnLongClickListener: apasare lunga (consumat=true)");
            return true;
        });
        content.addView(button);
    }

    private void setupCheckedDemo() {
        View panel = inflatePanel(R.string.panel_checked);
        LinearLayout content = panel.findViewById(R.id.panelContent);

        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(R.string.checkbox_label);
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) ->
                appendEvent("OnCheckedChangeListener (CheckBox): checked=" + isChecked));
        content.addView(checkBox);

        SwitchCompat switchView = new SwitchCompat(this);
        switchView.setText(R.string.switch_label);
        switchView.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                appendEvent("OnCheckedChangeListener (SwitchCompat): checked=" + isChecked);
            }
        });
        content.addView(switchView);
    }

    private void setupTextDemo() {
        View panel = inflatePanel(R.string.panel_text);
        LinearLayout content = panel.findViewById(R.id.panelContent);

        EditText editText = new EditText(this);
        editText.setHint(R.string.edittext_hint);
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // optional — exemplu minimal foloseste doar afterTextChanged
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // apelat la fiecare modificare a textului
            }

            @Override
            public void afterTextChanged(Editable s) {
                appendEvent("TextWatcher.afterTextChanged: len=" + s.length()
                        + " text=\"" + s + "\"");
            }
        });
        content.addView(editText);
    }

    private void setupTouchDemo() {
        View panel = inflatePanel(R.string.panel_touch);
        LinearLayout content = panel.findViewById(R.id.panelContent);

        TextView touchTarget = new TextView(this);
        touchTarget.setText(R.string.label_touch);
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        touchTarget.setPadding(pad, pad, pad, pad);
        touchTarget.setBackgroundColor(0xFFE0E0E0);
        touchTarget.setOnTouchListener((v, event) -> {
            String action = motionActionName(event.getActionMasked());
            appendEvent("OnTouchListener: action=" + action
                    + " x=" + event.getX() + " y=" + event.getY());
            // false = View-ul poate procesa in continuare ca click, daca e cazul
            return false;
        });
        content.addView(touchTarget);
    }

    /**
     * Încarcă {@link R.layout#panel_event} în {@link #panelContainer} prin {@code inflate}
     * cu {@code attachToRoot=true}: elementul nou se adaugă direct în container.
     */
    private View inflatePanel(int titleResId) {
        View panel = layoutInflater.inflate(R.layout.panel_event, panelContainer, true);
        TextView title = panel.findViewById(R.id.panelTitle);
        title.setText(titleResId);
        return panel;
    }

    private void appendEvent(String message) {
        String time = DateFormat.format("HH:mm:ss", new Date()).toString();
        eventLog.append(time).append("  ").append(message).append('\n');
        refreshLog();
    }

    private void refreshLog() {
        eventLogView.setText(eventLog.toString());
    }

    private static String motionActionName(int action) {
        return switch (action) {
            case MotionEvent.ACTION_DOWN -> "ACTION_DOWN";
            case MotionEvent.ACTION_UP -> "ACTION_UP";
            case MotionEvent.ACTION_MOVE -> "ACTION_MOVE";
            case MotionEvent.ACTION_CANCEL -> "ACTION_CANCEL";
            default -> "ACTION_" + action;
        };
    }
}