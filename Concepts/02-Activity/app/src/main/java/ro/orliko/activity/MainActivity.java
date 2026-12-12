package ro.orliko.activity;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_02";
    private static final String STATE_KEY_VISIT_COUNT = "visitCount";
    private static final String STATE_KEY_LAST_EVENT = "lastEvent";

    private final StringBuilder onScreenLog = new StringBuilder();
    private ScrollView scrollView;
    private TextView logView;
    private int visitCount;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Activitatea se creeaza (prima data sau dupa ce a fost distrusa si recreata).
        logLifecycle("onCreate", detailBundle(savedInstanceState));

        if (savedInstanceState != null) {
            visitCount = savedInstanceState.getInt(STATE_KEY_VISIT_COUNT, visitCount);
            String last = savedInstanceState.getString(STATE_KEY_LAST_EVENT);
            if (last != null) {
                appendOnScreen("(onCreate: savedInstanceState present, lastEvent=" + last + ")");
            }
        }

        int pad = (int) (12 * getResources().getDisplayMetrics().density);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView hint = new TextView(this);
        hint.setText(
                "Rotiti dispozitivul, apasati Home sau Recent apps, apoi reveniti. "
                        + "Folositi butoanele de mai jos sau logcat (tag ORLIKO_02).");
        hint.setTextSize(13f);
        root.addView(hint, layoutWrap(pad / 2));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button clearButton = new Button(this);
        clearButton.setText("Sterge jurnal");
        clearButton.setOnClickListener(v -> {
            onScreenLog.setLength(0);
            refreshOnScreenLog();
            logLifecycle("UI", "on-screen log cleared by user");
        });

        Button finishButton = new Button(this);
        finishButton.setText("Inchide");
        finishButton.setOnClickListener(v -> {
            logLifecycle("UI", "finish() requested by user");
            finish();
        });

        LinearLayout.LayoutParams buttonLp = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f);
        buttons.addView(clearButton, buttonLp);
        buttons.addView(finishButton, buttonLp);
        root.addView(buttons, layoutWrap(pad / 2));

        logView = new TextView(this);
        logView.setTextSize(11f);
        logView.setTypeface(android.graphics.Typeface.MONOSPACE);
        logView.setTextIsSelectable(true);

        scrollView = new ScrollView(this);
        scrollView.addView(logView);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f);
        root.addView(scrollView, scrollLp);

        setContentView(root);
        refreshOnScreenLog();
    }

  // Apelat imediat dupa onCreate; UI-ul este deja creat.
    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        logLifecycle("onPostCreate", detailBundle(savedInstanceState));
    }

    // Activitatea devine vizibila (incă nu poate primi input de la utilizator).
    @Override
    protected void onStart() {
        super.onStart();
        logLifecycle("onStart", null);
    }

    // Activitatea revine in prim-plan, dupa onStop (ex. utilizatorul s-a intoar la aplicatie).
    @Override
    protected void onRestart() {
        super.onRestart();
        logLifecycle("onRestart", null);
    }

    // Activitatea este in prim-plan si interactioneaza cu utilizatorul.
    @Override
    protected void onResume() {
        super.onResume();
        logLifecycle("onResume", null);
    }

  // Apelat imediat dupa onResume.
    @Override
    protected void onPostResume() {
        super.onPostResume();
        logLifecycle("onPostResume", null);
    }

    // Fereastra castiga sau pierde focusul (util pentru tastatura / dialoguri).
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        logLifecycle("onWindowFocusChanged", "hasFocus=" + hasFocus);
    }

    // Utilizatorul paraseste aplicatia (ex. apasa Home); urmeaza de obicei onPause.
    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        logLifecycle("onUserLeaveHint", null);
    }

    // Activitatea pierde focusul (partial sau total) dar poate fi inca vizibila.
    @Override
    protected void onPause() {
        super.onPause();
        logLifecycle("onPause", null);
    }

    // Activitatea nu mai este vizibila utilizatorului.
    @Override
    protected void onStop() {
        super.onStop();
        logLifecycle("onStop", null);
    }

    // Salvare stare tranzitorie inainte de distrugere sau recreare (ex. rotire ecran).
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        visitCount++;
        outState.putInt(STATE_KEY_VISIT_COUNT, visitCount);
        String stamp = formatNow() + " onSaveInstanceState";
        outState.putString(STATE_KEY_LAST_EVENT, stamp);
        super.onSaveInstanceState(outState);
        logLifecycle("onSaveInstanceState", "visitCount=" + visitCount);
    }

    // Restaurare stare dupa onStart (in paralel sau dupa onCreate, in functie de versiune).
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        visitCount = savedInstanceState.getInt(STATE_KEY_VISIT_COUNT, visitCount);
        logLifecycle("onRestoreInstanceState",
                "visitCount=" + visitCount
                        + ", lastEvent=" + savedInstanceState.getString(STATE_KEY_LAST_EVENT));
    }

    // Activitatea este distrusa; eliberare resurse.
    @Override
    protected void onDestroy() {
        logLifecycle("onDestroy", "isFinishing=" + isFinishing());
        super.onDestroy();
    }

    private void logLifecycle(String method, @Nullable String detail) {
        String line = formatNow() + "  " + method;
        if (detail != null && !detail.isEmpty()) {
            line += "  {" + detail + "}";
        }
        Log.i(LOG_TAG, line);
        appendOnScreen(line);
    }

    private void appendOnScreen(String line) {
        onScreenLog.append(line).append('\n');
        if (logView != null) {
            refreshOnScreenLog();
        }
    }

    private void refreshOnScreenLog() {
        logView.setText(onScreenLog.toString());
        if (scrollView != null) {
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
        }
    }

    private static String formatNow() {
        return DateFormat.format("HH:mm:ss.SSS", new Date()).toString();
    }

    private static String detailBundle(@Nullable Bundle bundle) {
        if (bundle == null) {
            return "savedInstanceState=null";
        }
        return "savedInstanceState=present, keys=" + bundle.size();
    }

    private static LinearLayout.LayoutParams layoutWrap(int bottomMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = bottomMarginPx;
        return lp;
    }
}