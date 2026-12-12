package ro.orliko.applicationcontext;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.util.Locale;

/**
 * Context (android.content.Context) e obiectul prin care codul interacționează cu sistemul solicitând:
 * numele pachetului, string-uri/drawable, fisiere private, servicii (NOTIFICATION_SERVICE, ...).
 *
 * Activity si Application EXTIND amandoua Context (Context nu mosteneste Application).
 *   - this = contextul acestui ecran; dispare cand ecranul e distrus (rotire, finish, ...)
 *   - getApplicationContext() = contextul aplicatiei; traieste cat traieste procesul (unul pe proces)
 *
 */
public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_03";

    // Construieste UI-ul: raport text despre cele doua contexte.
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String report = buildContextReport();
        Log.i(LOG_TAG, "Context report generated in MainActivity");

        TextView textView = new TextView(this);
        textView.setTextSize(11f);
        textView.setTypeface(android.graphics.Typeface.MONOSPACE);
        textView.setTextIsSelectable(true);
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        textView.setPadding(pad, pad, pad, pad);
        textView.setText(report);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(textView);
        setContentView(scrollView);
    }

    // Compara contextul Activity cu application context si listeaza API-uri comune.
    private String buildContextReport() {
        StringBuilder out = new StringBuilder();

        // this = contextul acestui ecran (clasa Activity este un Context).
        Context activityContext = this;
        // Apel pe Context din framework; nu e definit in acest fisier.
        Context applicationContext = getApplicationContext();
        // Acelasi obiect ca mai sus, dar tipat Application (subclasa din manifest).
        Application application = getApplication();

        appendSection(out, "IDENTITATE CONTEXT");
        out.append(describeContext("this (Activity)", activityContext));
        out.append(describeContext("getApplicationContext()", applicationContext));
        out.append(describeContext("getApplication()", application));

        // Trebuie false: Activity si Application sunt instante diferite.
        out.append("activityContext == applicationContext: ")
                .append(activityContext == applicationContext).append('\n');
        // Trebuie true: getApplicationContext() si getApplication() sunt acelasi obiect.
        out.append("applicationContext == getApplication(): ")
                .append(applicationContext == application).append('\n');

        // Un singur application context pe proces: acelasi pointer la fiecare apel.
        Context secondAppCtx = getApplicationContext();
        out.append("getApplicationContext() reapelat — acelasi obiect: ")
                .append(applicationContext == secondAppCtx).append('\n');

        out.append('\n').append(
                "Nota: nu pastrati referinte statice la contextul Activity; "
                        + "folositi application context pentru obiecte long-lived.\n");

        appendSection(out, "PACHET SI PROCES");
        out.append("getPackageName(): ").append(getPackageName()).append('\n');
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            out.append("getOpPackageName(): ").append(getOpPackageName()).append('\n');
        }
        ApplicationInfo appInfo = getApplicationInfo();
        out.append("ApplicationInfo.processName: ").append(appInfo.processName).append('\n');
        out.append("ApplicationInfo.uid: ").append(appInfo.uid).append('\n');

        appendSection(out, "RESURSE PRIN CONTEXT");
        out.append("getString(R.string.demo_string): ")
                .append(getString(R.string.demo_string)).append('\n');
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        out.append("DisplayMetrics.densityDpi: ").append(metrics.densityDpi).append('\n');
        out.append("DisplayMetrics.density: ").append(metrics.density).append('\n');
        Configuration config = getResources().getConfiguration();
        Locale locale = config.getLocales().isEmpty()
                ? Locale.getDefault()
                : config.getLocales().get(0);
        out.append("Configuration locale: ").append(locale).append('\n');
        out.append("theme (resource id): 0x")
                .append(Integer.toHexString(getTheme().hashCode())).append(" (tema activa)\n");

        appendSection(out, "DIRECTOARE STOCARE");
        appendDirComparison(out, "getFilesDir()", activityContext, applicationContext);
        appendDirComparison(out, "getCacheDir()", activityContext, applicationContext);
        appendDirComparison(out, "getDataDir()", activityContext, applicationContext);
        appendDirComparison(out, "getCodeCacheDir()", activityContext, applicationContext);

        appendSection(out, "SYSTEM SERVICES (getSystemService)");
        logSystemService(out, Context.ACTIVITY_SERVICE, ActivityManager.class);
        logSystemService(out, Context.INPUT_METHOD_SERVICE, InputMethodManager.class);
        logSystemService(out, Context.NOTIFICATION_SERVICE, null);

        appendSection(out, "ALTE API-URI CONTEXT");
        out.append("getContentResolver(): ")
                .append(getContentResolver().getClass().getName()).append('\n');
        out.append("getAssets(): ")
                .append(getAssets().getClass().getName()).append('\n');
        out.append("ContextDemoApplication din manifest: ");
        ContextDemoApplication fromApp = ContextDemoApplication.getInstance();
        if (fromApp != null) {
            out.append(fromApp.getClass().getName())
                    .append(" hash=").append(Integer.toHexString(System.identityHashCode(fromApp)))
                    .append('\n');
            out.append("  acelasi Application ca getApplication(): ")
                    .append(fromApp == application).append('\n');
        } else {
            out.append("(indisponibil)\n");
        }

        return out.toString();
    }

    private static void appendSection(StringBuilder out, String title) {
        out.append("\n=== ").append(title).append(" ===\n");
    }

    private static String describeContext(String label, Context context) {
        StringBuilder line = new StringBuilder();
        line.append(label).append('\n');
        line.append("  class: ").append(context.getClass().getName()).append('\n');
        line.append("  identityHashCode: 0x")
                .append(Integer.toHexString(System.identityHashCode(context))).append('\n');
        return line.toString();
    }

    private static void appendDirComparison(
            StringBuilder out,
            String methodLabel,
            Context activityContext,
            Context applicationContext) {
        File fromActivity = dirForLabel(methodLabel, activityContext);
        File fromApp = dirForLabel(methodLabel, applicationContext);
        out.append(methodLabel).append('\n');
        out.append("  via Activity:     ").append(pathOrNull(fromActivity)).append('\n');
        out.append("  via Application:  ").append(pathOrNull(fromApp)).append('\n');
        out.append("  aceeasi cale: ").append(pathsEqual(fromActivity, fromApp)).append('\n');
    }

    private static File dirForLabel(String methodLabel, Context context) {
        switch (methodLabel) {
            case "getFilesDir()":
                return context.getFilesDir();
            case "getCacheDir()":
                return context.getCacheDir();
            case "getDataDir()":
                return context.getDataDir();
            case "getCodeCacheDir()":
                return context.getCodeCacheDir();
            default:
                return null;
        }
    }

    private static String pathOrNull(File file) {
        return file != null ? file.getAbsolutePath() : "null";
    }

    private static boolean pathsEqual(File a, File b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.getAbsolutePath().equals(b.getAbsolutePath());
    }

    private void logSystemService(StringBuilder out, String serviceName, Class<?> expectedType) {
        Object service = getSystemService(serviceName);
        out.append(serviceName).append('\n');
        if (service == null) {
            out.append("  (null)\n");
            return;
        }
        out.append("  implementation: ").append(service.getClass().getName()).append('\n');
        if (expectedType != null) {
            out.append("  isInstanceOf ")
                    .append(expectedType.getSimpleName()).append(": ")
                    .append(expectedType.isInstance(service)).append('\n');
        }
    }
}