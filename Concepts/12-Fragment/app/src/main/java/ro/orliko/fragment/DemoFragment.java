package ro.orliko.fragment;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Fragment didactic: jurnalizează callback-urile de ciclu de viață (în special
 * {@code onCreateView} / {@code onDestroyView}) pe ecran și în Logcat.
 */
public class DemoFragment extends Fragment {

    private static int nextSerial = 1;

    private final int serial = nextSerial++;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        log("onAttach");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        log("onCreate", savedInstanceState != null ? "savedInstanceState prezent" : "fără savedInstanceState");
    }

    /**
     * Construiește ierarhia de componente View a Fragment-ului (UI programatic).
     * La {@code replace}/{@code remove} sau la recrearea Activity, view-ul se distruge în
     * {@link #onDestroyView()}; o nouă apariție pe ecran trece din nou pe aici.
     */
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        log("onCreateView");

        Context context = requireContext();
        int pad = dp(16);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Color.parseColor("#E3F2FD"));
        root.setPadding(pad, pad, pad, pad);

        TextView label = new TextView(context);
        label.setText("DemoFragment #" + serial);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        label.setGravity(Gravity.CENTER);
        root.addView(
                label,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        log("onViewCreated");
    }

    @Override
    public void onStart() {
        super.onStart();
        log("onStart");
    }

    @Override
    public void onResume() {
        super.onResume();
        log("onResume");
    }

    @Override
    public void onPause() {
        log("onPause");
        super.onPause();
    }

    @Override
    public void onStop() {
        log("onStop");
        super.onStop();
    }

    /** View-ul din {@link #onCreateView} nu mai este valabil după acest callback. */
    @Override
    public void onDestroyView() {
        log("onDestroyView");
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        log("onDestroy");
        super.onDestroy();
    }

    @Override
    public void onDetach() {
        log("onDetach");
        super.onDetach();
    }

    private void log(String event) {
        log(event, null);
    }

    private void log(String event, @Nullable String detail) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).appendLifecycleLog("Fragment#" + serial, event, detail);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
