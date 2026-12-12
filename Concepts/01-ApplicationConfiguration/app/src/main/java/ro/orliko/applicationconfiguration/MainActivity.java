package ro.orliko.applicationconfiguration;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.FeatureInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_01";

    // Creeaza UI-ul: un TextView derulabil cu raportul citit din manifest la runtime.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView textView = new TextView(this);
        textView.setTextSize(12f);
        textView.setTypeface(android.graphics.Typeface.MONOSPACE);
        textView.setTextIsSelectable(true);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        textView.setPadding(pad, pad, pad, pad);
        textView.setText(buildManifestReport());

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(textView);
        setContentView(scrollView);
    }

    // Construieste textul afisat: identitate, permisiuni, feature-uri, activitati, intent-uri, ecran.
    private String buildManifestReport() {
        StringBuilder out = new StringBuilder();
        PackageManager pm = getPackageManager();
        String packageName = getPackageName();

        try {
            PackageInfo packageInfo = loadPackageInfo(pm, packageName);
            ApplicationInfo appInfo = packageInfo.applicationInfo;

            appendSection(out, "IDENTITY");
            out.append("package: ").append(packageName).append('\n');
            out.append("versionName: ").append(packageInfo.versionName).append('\n');
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                out.append("versionCode: ").append(packageInfo.getLongVersionCode()).append('\n');
            } else {
                out.append("versionCode: ").append(packageInfo.versionCode).append('\n');
            }
            if (appInfo != null) {
                out.append("minSdk (manifest): ").append(appInfo.minSdkVersion).append('\n');
                out.append("targetSdk (manifest): ").append(appInfo.targetSdkVersion).append('\n');
                out.append("label: ").append(appInfo.loadLabel(pm)).append('\n');
                out.append("process: ").append(appInfo.processName).append('\n');
                out.append("taskAffinity: ").append(appInfo.taskAffinity).append('\n');
                if (appInfo.theme != 0) {
                    out.append("themeResId: 0x").append(Integer.toHexString(appInfo.theme)).append('\n');
                }
            }
            out.append("deviceSdk: ").append(Build.VERSION.SDK_INT).append('\n');

            appendSection(out, "REQUESTED PERMISSIONS (uses-permission)");
            if (packageInfo.requestedPermissions == null || packageInfo.requestedPermissions.length == 0) {
                out.append("(none)\n");
            } else {
                for (int i = 0; i < packageInfo.requestedPermissions.length; i++) {
                    String perm = packageInfo.requestedPermissions[i];
                    int granted = packageInfo.requestedPermissionsFlags != null
                            ? packageInfo.requestedPermissionsFlags[i]
                            : 0;
                    boolean runtimeGranted = ContextCompat.checkSelfPermission(this, perm)
                            == PackageManager.PERMISSION_GRANTED;
                    out.append("  ").append(perm);
                    out.append("  installGranted=").append(
                            (granted & PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0);
                    out.append("  runtimeGranted=").append(runtimeGranted).append('\n');
                }
            }

            appendSection(out, "CUSTOM PERMISSION (permission)");
            dumpDeclaredPermissions(pm, packageInfo, out);

            appendSection(out, "USES-FEATURE");
            if (packageInfo.reqFeatures == null || packageInfo.reqFeatures.length == 0) {
                out.append("(none)\n");
            } else {
                for (FeatureInfo feature : packageInfo.reqFeatures) {
                    out.append("  ").append(formatFeature(feature));
                    out.append("  required=").append(featureIsRequired(feature)).append('\n');
                }
            }

            appendSection(out, "APPLICATION ATTRIBUTES (runtime view)");
            if (appInfo != null) {
                appendApplicationFlags(appInfo, out);
                appendMetaData("application meta-data", appInfo.metaData, out);
            }

            appendSection(out, "ACTIVITIES & ALIASES");
            if (packageInfo.activities == null || packageInfo.activities.length == 0) {
                out.append("(none)\n");
            } else {
                List<ActivityInfo> sorted = new ArrayList<>();
                Collections.addAll(sorted, packageInfo.activities);
                Collections.sort(sorted, (a, b) -> a.name.compareTo(b.name));
                for (ActivityInfo activity : sorted) {
                    dumpActivity(pm, activity, out);
                }
            }

            appendSection(out, "INTENT FILTERS (merged, via PackageManager)");
            dumpIntentQueries(pm, packageName, out);

            appendSection(out, "SUPPORTS-SCREENS (device context)");
            Configuration config = getResources().getConfiguration();
            DisplayMetrics metrics = getResources().getDisplayMetrics();
            out.append("screenLayout: ").append(config.screenLayout).append('\n');
            out.append("smallestScreenWidthDp: ").append(config.smallestScreenWidthDp).append('\n');
            out.append("densityDpi: ").append(metrics.densityDpi).append('\n');
        } catch (PackageManager.NameNotFoundException e) {
            out.append("Error reading package info: ").append(e.getMessage());
        }

        return out.toString();
    }

    // Citeste PackageInfo cu activitati, permisiuni, meta-data si configurari (API vechi / noi).
    private static PackageInfo loadPackageInfo(PackageManager pm, String packageName)
            throws PackageManager.NameNotFoundException {
        long flags = PackageManager.GET_ACTIVITIES
                | PackageManager.GET_PERMISSIONS
                | PackageManager.GET_META_DATA
                | PackageManager.GET_CONFIGURATIONS;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags));
        }
        return pm.getPackageInfo(packageName, (int) flags);
    }

    // Adauga un titlu de sectiune in raport.
    private static void appendSection(StringBuilder out, String title) {
        out.append('\n').append("=== ").append(title).append(" ===\n");
    }

    // Listeaza permisiunile definite de acest pachet (<permission> in manifest), daca exista.
    private void dumpDeclaredPermissions(PackageManager pm, PackageInfo packageInfo, StringBuilder out) {
        if (packageInfo.permissions == null || packageInfo.permissions.length == 0) {
            out.append("(none)\n");
            return;
        }
        for (PermissionInfo declared : packageInfo.permissions) {
            out.append("  name: ").append(declared.name).append('\n');
            out.append("    protectionLevel: ")
                    .append(permissionProtectionLabel(declared.protectionLevel)).append('\n');
            CharSequence label = declared.loadLabel(pm);
            if (!TextUtils.isEmpty(label)) {
                out.append("    label: ").append(label).append('\n');
            }
        }
    }

    // Traduce protectionLevel numeric in eticheta din manifest (normal, dangerous, ...).
    private static String permissionProtectionLabel(int level) {
        int base = level & PermissionInfo.PROTECTION_MASK_BASE;
        switch (base) {
            case PermissionInfo.PROTECTION_NORMAL:
                return "normal";
            case PermissionInfo.PROTECTION_DANGEROUS:
                return "dangerous";
            case PermissionInfo.PROTECTION_SIGNATURE:
                return "signature";
            case PermissionInfo.PROTECTION_SIGNATURE_OR_SYSTEM:
                return "signatureOrSystem";
            default:
                return "0x" + Integer.toHexString(level);
        }
    }

    // Formateaza un uses-feature: nume sau versiune OpenGL ES.
    private static String formatFeature(FeatureInfo feature) {
        if (feature.name != null) {
            return feature.name;
        }
        return "reqGlEsVersion=0x" + Integer.toHexString(feature.reqGlEsVersion);
    }

    // True daca feature-ul e marcat required in manifest (FLAG_REQUIRED pe API 24+).
    private static boolean featureIsRequired(FeatureInfo feature) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return feature.flags != 0 && (feature.flags & FeatureInfo.FLAG_REQUIRED) != 0;
        }
        return true;
    }

    // Scrie atributele ApplicationInfo vizibile la runtime (allowBackup, largeHeap, etc.).
    private static void appendApplicationFlags(ApplicationInfo appInfo, StringBuilder out) {
        out.append("allowBackup: ").append((appInfo.flags & ApplicationInfo.FLAG_ALLOW_BACKUP) != 0).append('\n');
        out.append("hardwareAccelerated: ")
                .append((appInfo.flags & ApplicationInfo.FLAG_HARDWARE_ACCELERATED) != 0).append('\n');
        out.append("largeHeap: ").append((appInfo.flags & ApplicationInfo.FLAG_LARGE_HEAP) != 0).append('\n');
        out.append("supportsRtl: ").append((appInfo.flags & ApplicationInfo.FLAG_SUPPORTS_RTL) != 0).append('\n');
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            out.append("usesCleartextTraffic: ")
                    .append((appInfo.flags & ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) != 0)
                    .append('\n');
        }
        out.append("debuggable: ").append((appInfo.flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0).append('\n');
    }

    // Adauga cheile meta-data din Bundle (aplicatie sau activitate).
    private static void appendMetaData(String heading, Bundle metaData, StringBuilder out) {
        out.append(heading).append(":\n");
        if (metaData == null || metaData.isEmpty()) {
            out.append("  (none)\n");
            return;
        }
        for (String key : metaData.keySet()) {
            Object value = metaData.get(key);
            out.append("  ").append(key).append(" = ").append(value).append('\n');
        }
    }

    // Detaliaza o activitate sau un activity-alias: export, launchMode, label, meta-data.
    private void dumpActivity(PackageManager pm, ActivityInfo activity, StringBuilder out) {
        out.append('\n');
        boolean isAlias = activity.targetActivity != null;
        out.append(isAlias ? "activity-alias: " : "activity: ").append(activity.name).append('\n');
        if (isAlias) {
            out.append("  targetActivity: ").append(activity.targetActivity).append('\n');
        }
        out.append("  exported: ").append(activity.exported).append('\n');
        out.append("  enabled: ").append(activity.enabled).append('\n');
        out.append("  launchMode: ").append(launchModeLabel(activity.launchMode)).append('\n');
        out.append("  screenOrientation: ")
                .append(screenOrientationLabel(activity.screenOrientation)).append('\n');
        out.append("  configChanges: ").append(configChangesLabel(activity.configChanges)).append('\n');
        out.append("  softInputMode: ").append(softInputModeLabel(activity.softInputMode)).append('\n');
        CharSequence label = activity.loadLabel(pm);
        if (!TextUtils.isEmpty(label)) {
            out.append("  label: ").append(label).append('\n');
        }
        appendMetaData("  meta-data", activity.metaData, out);
    }

    // Interogheaza PackageManager pentru MAIN/LAUNCHER, deep link si VIEW https.
    private void dumpIntentQueries(PackageManager pm, String packageName, StringBuilder out) {
        dumpResolveList(pm, launcherIntent(packageName), "MAIN + LAUNCHER", out);

        Intent deepLink = new Intent(Intent.ACTION_VIEW);
        deepLink.setData(android.net.Uri.parse("manifestdemo://info"));
        deepLink.setPackage(packageName);
        dumpResolveList(pm, deepLink, "VIEW manifestdemo://info", out);

        Intent https = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://developer.android.com"));
        https.setPackage(packageName);
        dumpResolveList(pm, https, "VIEW https (queries visibility)", out);
    }

    // Construieste Intent-ul MAIN + LAUNCHER pentru pachetul curent (cele doua iconite).
    private static Intent launcherIntent(String packageName) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setPackage(packageName);
        return intent;
    }

    // Listeaza componentele care rezolva un Intent si filtrele asociate, daca API-ul le expune.
    private void dumpResolveList(PackageManager pm, Intent intent, String title, StringBuilder out) {
        out.append('\n').append(title).append('\n');
        List<ResolveInfo> matches = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        if (matches.isEmpty()) {
            out.append("  (no matching component)\n");
            return;
        }
        for (ResolveInfo info : matches) {
            ActivityInfo ai = info.activityInfo;
            out.append("  component: ").append(ai.name).append('\n');
            if (info.filter != null) {
                appendIntentFilter(info.filter, out);
            } else {
                out.append("    (filter details not exposed on this API level)\n");
            }
        }
    }

    // Scrie actiunile, categoriile, schemele si host-urile dintr-un IntentFilter.
    private static void appendIntentFilter(android.content.IntentFilter filter, StringBuilder out) {
        if (filter.countActions() > 0) {
            out.append("    actions: ");
            for (int i = 0; i < filter.countActions(); i++) {
                if (i > 0) {
                    out.append(", ");
                }
                out.append(filter.getAction(i));
            }
            out.append('\n');
        }
        if (filter.countCategories() > 0) {
            out.append("    categories: ");
            for (int i = 0; i < filter.countCategories(); i++) {
                if (i > 0) {
                    out.append(", ");
                }
                out.append(filter.getCategory(i));
            }
            out.append('\n');
        }
        if (filter.countDataSchemes() > 0) {
            out.append("    dataSchemes: ");
            for (int i = 0; i < filter.countDataSchemes(); i++) {
                if (i > 0) {
                    out.append(", ");
                }
                out.append(filter.getDataScheme(i));
            }
            out.append('\n');
        }
        if (filter.countDataAuthorities() > 0) {
            out.append("    dataHosts: ");
            for (int i = 0; i < filter.countDataAuthorities(); i++) {
                if (i > 0) {
                    out.append(", ");
                }
                out.append(filter.getDataAuthority(i).getHost());
            }
            out.append('\n');
        }
    }

    // Traduce screenOrientation din ActivityInfo in text.
    private static String screenOrientationLabel(int orientation) {
        switch (orientation) {
            case ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED:
                return "unspecified";
            case ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE:
                return "landscape";
            case ActivityInfo.SCREEN_ORIENTATION_PORTRAIT:
                return "portrait";
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR:
                return "sensor";
            case ActivityInfo.SCREEN_ORIENTATION_BEHIND:
                return "behind";
            case ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR:
                return "fullSensor";
            default:
                return String.valueOf(orientation);
        }
    }

    // Traduce launchMode din ActivityInfo in text (standard, singleTop, ...).
    private static String launchModeLabel(int mode) {
        switch (mode) {
            case ActivityInfo.LAUNCH_MULTIPLE:
                return "standard";
            case ActivityInfo.LAUNCH_SINGLE_TOP:
                return "singleTop";
            case ActivityInfo.LAUNCH_SINGLE_TASK:
                return "singleTask";
            case ActivityInfo.LAUNCH_SINGLE_INSTANCE:
                return "singleInstance";
            default:
                return String.valueOf(mode);
        }
    }

    // Descompune masca configChanges in nume de tipuri (orientation|screenSize|...).
    private static String configChangesLabel(int changes) {
        if (changes == 0) {
            return "(none)";
        }
        List<String> parts = new ArrayList<>();
        if ((changes & ActivityInfo.CONFIG_ORIENTATION) != 0) {
            parts.add("orientation");
        }
        if ((changes & ActivityInfo.CONFIG_SCREEN_SIZE) != 0) {
            parts.add("screenSize");
        }
        if ((changes & ActivityInfo.CONFIG_KEYBOARD_HIDDEN) != 0) {
            parts.add("keyboardHidden");
        }
        if ((changes & ActivityInfo.CONFIG_LOCALE) != 0) {
            parts.add("locale");
        }
        if ((changes & ActivityInfo.CONFIG_LAYOUT_DIRECTION) != 0) {
            parts.add("layoutDirection");
        }
        if ((changes & ActivityInfo.CONFIG_UI_MODE) != 0) {
            parts.add("uiMode");
        }
        if (parts.isEmpty()) {
            return "0x" + Integer.toHexString(changes);
        }
        return TextUtils.join("|", parts) + " (0x" + Integer.toHexString(changes) + ")";
    }

    // Descompune softInputMode in stare tastatura + tip ajustare (stateHidden|adjustResize).
    private static String softInputModeLabel(int mode) {
        int adjust = mode & android.view.WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST;
        int state = mode & android.view.WindowManager.LayoutParams.SOFT_INPUT_MASK_STATE;
        StringBuilder label = new StringBuilder();
        switch (state) {
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_UNSPECIFIED:
                label.append("stateUnspecified");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED:
                label.append("stateUnchanged");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN:
                label.append("stateHidden");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN:
                label.append("stateAlwaysHidden");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE:
                label.append("stateVisible");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE:
                label.append("stateAlwaysVisible");
                break;
            default:
                label.append("state=").append(state);
        }
        label.append('|');
        switch (adjust) {
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_UNSPECIFIED:
                label.append("adjustUnspecified");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE:
                label.append("adjustResize");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN:
                label.append("adjustPan");
                break;
            case android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING:
                label.append("adjustNothing");
                break;
            default:
                label.append("adjust=").append(adjust);
        }
        return label.toString();
    }
}
