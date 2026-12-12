package ro.orliko.viewslayouts;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_04";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ConstraintLayout root = findViewById(R.id.root);
        TextView info = findViewById(R.id.infoFromCode);
        info.setText(describeChildren(root));
    }

    private static String describeChildren(ViewGroup root) {
        StringBuilder out = new StringBuilder();
        out.append("root: ").append(root.getClass().getSimpleName()).append('\n');
        out.append("childCount: ").append(root.getChildCount()).append('\n');
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            out.append("  [").append(i).append("] ")
                    .append(child.getClass().getSimpleName());
            if (child.getId() != View.NO_ID) {
                out.append(" id=").append(child.getResources().getResourceEntryName(child.getId()));
            }
            out.append('\n');
        }
        return out.toString();
    }
}
