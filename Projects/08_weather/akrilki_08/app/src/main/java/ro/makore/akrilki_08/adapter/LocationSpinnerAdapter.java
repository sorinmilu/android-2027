package ro.makore.akrilki_08.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

import ro.makore.akrilki_08.R;

public class LocationSpinnerAdapter extends ArrayAdapter<String> {
    private final Context context;
    private final List<String> locations;
    private final String currentLocation;

    public LocationSpinnerAdapter(@NonNull Context context, @NonNull List<String> locations,
                                  String currentLocation) {
        super(context, R.layout.spinner_item_location, locations);
        this.context = context;
        this.locations = locations;
        this.currentLocation = currentLocation;
        setDropDownViewResource(R.layout.spinner_dropdown_item_location);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.spinner_item_location, parent, false);
        }
        bindText((TextView) convertView, locations.get(position));
        ((TextView) convertView).setTextColor(ContextCompat.getColor(context, android.R.color.white));
        return convertView;
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.spinner_dropdown_item_location, parent, false);
        }
        TextView textView = (TextView) convertView;
        bindText(textView, locations.get(position));
        textView.setTextColor(ContextCompat.getColor(context, android.R.color.black));
        textView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
        return convertView;
    }

    private void bindText(TextView textView, String location) {
        if (location != null && location.equals(currentLocation)) {
            textView.setText(context.getString(R.string.current_suffix, location));
        } else {
            textView.setText(location);
        }
    }
}
