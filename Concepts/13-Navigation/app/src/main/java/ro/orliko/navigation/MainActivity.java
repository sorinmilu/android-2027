package ro.orliko.navigation;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_13";

    private NavController navController;
    private TextView txtNavReport;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtNavReport = findViewById(R.id.txtNavReport);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host);
        navController = navHost.getNavController();
        NavigationUI.setupWithNavController(bottomNav, navController);

        navController.addOnDestinationChangedListener(this::onDestinationChanged);
        updateNavReport(navController.getCurrentDestination());
    }

    private void onDestinationChanged(
            NavController controller,
            NavDestination destination,
            @Nullable Bundle arguments) {
        String label = destination.getLabel() != null
                ? destination.getLabel().toString()
                : "—";
        Log.d(LOG_TAG, "destination id=" + destination.getId() + " label=" + label);
        updateNavReport(destination);
    }

    private void updateNavReport(@Nullable NavDestination destination) {
        if (destination == null) {
            txtNavReport.setText("NavController: (nicio destinatie)");
            return;
        }
        String entryName;
        try {
            entryName = getResources().getResourceEntryName(destination.getId());
        } catch (Exception e) {
            entryName = String.valueOf(destination.getId());
        }
        CharSequence label = destination.getLabel();
        StringBuilder report = new StringBuilder();
        report.append("NavController\n");
        report.append("destination id: @id/").append(entryName).append('\n');
        report.append("label: ").append(label != null ? label : "—").append('\n');
        report.append("graph: res/navigation/nav_graph.xml\n");
        report.append("BottomNavigationView + NavigationUI.setupWithNavController\n");
        report.append("(concept #13 — nu FragmentTransaction manual, #12)");
        txtNavReport.setText(report);
    }
}