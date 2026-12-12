package ro.orliko.applicationcontext;

import android.app.Application;
import android.util.Log;

/**
 * Subclasa optionala a android.app.Application.
 * Application EXTINDE Context: acest obiect ESTE application context-ul procesului.
 * Fara android:name in manifest, sistemul ar crea tot un Application, dar clasa implicita.
 * onCreate ruleaza o data la pornirea procesului, inainte de orice Activity.
 *
 * Referinta statica de mai jos e doar didactica; in proiecte reale preferati
 * getApplicationContext() / DI, nu Activity pastrat static.
 */
public class ContextDemoApplication extends Application {

    public static final String LOG_TAG = "ORLIKO_03";

    private static ContextDemoApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        Log.i(LOG_TAG, "Application.onCreate — contextul aplicatiei este disponibil");
    }

    public static ContextDemoApplication getInstance() {
        return instance;
    }
}