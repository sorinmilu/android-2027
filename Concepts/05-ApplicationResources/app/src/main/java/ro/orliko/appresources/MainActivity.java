package ro.orliko.appresources;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_05";

    private int itemCount = 1;
    private TextView quantityLabel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView localeLine = findViewById(R.id.localeLine);
        localeLine.setText(getString(R.string.locale_line, currentLocaleLabel()));

        quantityLabel = findViewById(R.id.quantityLabel);
        Button minus = findViewById(R.id.buttonMinus);
        Button plus = findViewById(R.id.buttonPlus);
        minus.setOnClickListener(v -> {
            if (itemCount > 0) {
                itemCount--;
                refreshQuantity();
            }
        });
        plus.setOnClickListener(v -> {
            itemCount++;
            refreshQuantity();
        });
        refreshQuantity();

        populateApiLevels(findViewById(R.id.apiLevelsContainer));
    }

    private void refreshQuantity() {
        quantityLabel.setText(
                getResources().getQuantityString(R.plurals.item_count, itemCount, itemCount));
    }

    private void populateApiLevels(LinearLayout container) {
        container.removeAllViews();
        String[] levels = getResources().getStringArray(R.array.api_levels);
        int color = ContextCompat.getColor(this, R.color.body_text);
        float sizePx = getResources().getDimension(R.dimen.body_text_size);
        int gap = getResources().getDimensionPixelSize(R.dimen.padding_standard) / 4;

        for (int i = 0; i < levels.length; i++) {
            TextView row = new TextView(this);
            row.setText(levels[i]);
            row.setTextColor(color);
            row.setTextSize(TypedValue.COMPLEX_UNIT_PX, sizePx);
            if (i > 0) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = gap;
                row.setLayoutParams(lp);
            }
            container.addView(row);
        }
    }

    private String currentLocaleLabel() {
        Locale locale = getResources().getConfiguration().getLocales().get(0);
        return locale != null ? locale.toString() : "?";
    }
}
