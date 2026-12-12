package ro.makore.simple_weather.ui;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.Transformer;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ro.makore.simple_weather.R;
import ro.makore.simple_weather.databinding.ItemWeatherBinding;
import ro.makore.simple_weather.model.DailyWeatherItem;
import ro.makore.simple_weather.model.WeatherItem;

/**
 * Displays one card per forecast day. Each card contains a temperature line chart with
 * the weather icons of the day loaded through Glide and overlaid below the chart line.
 */
public class DailyWeatherAdapter extends RecyclerView.Adapter<DailyWeatherAdapter.ViewHolder> {

    /** Receives the day selected by the user. */
    public interface OnDayClickListener {
        void onDayClick(DailyWeatherItem day);
    }

    private static final int ICON_SIZE_DP = 40;
    private static final int ICON_BOTTOM_MARGIN_DP = 4;
    private static final float CHART_BOTTOM_OFFSET_DP = 56f;

    private final List<DailyWeatherItem> days = new ArrayList<>();
    private final OnDayClickListener listener;

    public DailyWeatherAdapter(OnDayClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<DailyWeatherItem> newDays) {
        days.clear();
        days.addAll(newDays);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemWeatherBinding binding = ItemWeatherBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyWeatherItem day = days.get(position);
        ItemWeatherBinding binding = holder.binding;
        Context context = binding.getRoot().getContext();

        binding.dateText.setText(day.date);
        binding.minMaxText.setText(String.format(Locale.US,
                context.getString(R.string.temp_range_format), day.minTemp, day.maxTemp));
        int count = day.items.size();
        binding.itemCountText.setText(context.getResources().getQuantityString(R.plurals.entries_count, count, count));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDayClick(day);
            }
        });

        bindChart(holder, day);
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        holder.cancelPendingIcons();
        clearIcons(holder.binding.chartFrame);
        super.onViewRecycled(holder);
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    // ---------- Chart ----------

    private void bindChart(ViewHolder holder, DailyWeatherItem day) {
        LineChart chart = holder.binding.temperatureChart;
        FrameLayout frame = holder.binding.chartFrame;
        Context context = chart.getContext();

        holder.cancelPendingIcons();
        clearIcons(frame);
        chart.setTag(day);

        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < day.items.size(); i++) {
            entries.add(new Entry(i, (float) day.items.get(i).temperature));
        }

        int lineColor = ContextCompat.getColor(context, R.color.chart_line);
        int textColor = MaterialColors.getColor(chart, com.google.android.material.R.attr.colorOnSurface, Color.BLACK);

        LineDataSet dataSet = new LineDataSet(entries, context.getString(R.string.chart_series_label));
        dataSet.setColor(lineColor);
        dataSet.setLineWidth(3f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(textColor);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(lineColor);
        dataSet.setFillAlpha(128);

        final String valueFormat = context.getString(R.string.chart_value_format);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format(Locale.US, valueFormat, value);
            }
        });

        chart.getXAxis().setEnabled(false);
        chart.getAxisLeft().setEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setTouchEnabled(false);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);
        chart.setDrawGridBackground(false);
        chart.setBackgroundColor(Color.TRANSPARENT);
        chart.setExtraOffsets(20f, 20f, 20f, CHART_BOTTOM_OFFSET_DP);
        chart.setData(new LineData(dataSet));
        chart.invalidate();

        scheduleIcons(holder, day, entries);
    }

    /** Places the icons once the chart has a size, so that the data-to-pixel transformer is valid. */
    private void scheduleIcons(ViewHolder holder, DailyWeatherItem day, List<Entry> entries) {
        LineChart chart = holder.binding.temperatureChart;
        FrameLayout frame = holder.binding.chartFrame;

        Runnable placeIcons = () -> {
            if (chart.getTag() == day) {
                placeIcons(chart, frame, day, entries);
            }
        };
        holder.pendingIcons = placeIcons;

        if (ViewCompat.isLaidOut(chart) && chart.getWidth() > 0) {
            chart.post(placeIcons);
            return;
        }

        View.OnLayoutChangeListener layoutListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (right - left > 0) {
                    v.removeOnLayoutChangeListener(this);
                    holder.layoutListener = null;
                    v.post(placeIcons);
                }
            }
        };
        holder.layoutListener = layoutListener;
        chart.addOnLayoutChangeListener(layoutListener);
    }

    private void placeIcons(LineChart chart, FrameLayout frame, DailyWeatherItem day, List<Entry> entries) {
        clearIcons(frame);

        Resources resources = frame.getResources();
        float density = resources.getDisplayMetrics().density;
        int iconSize = Math.round(ICON_SIZE_DP * density);
        int bottomMargin = Math.round(ICON_BOTTOM_MARGIN_DP * density);
        int top = Math.max(0, frame.getHeight() - iconSize - bottomMargin);

        Transformer transformer = chart.getTransformer(YAxis.AxisDependency.LEFT);
        String description = frame.getContext().getString(R.string.weather_icon_description);

        for (int i = 0; i < entries.size() && i < day.items.size(); i++) {
            WeatherItem item = day.items.get(i);
            if (item.iconUrl == null || item.iconUrl.isEmpty()) {
                continue;
            }

            float[] point = {entries.get(i).getX(), entries.get(i).getY()};
            transformer.pointValuesToPixel(point);

            ImageView iconView = new ImageView(frame.getContext());
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(iconSize, iconSize);
            params.leftMargin = Math.round(point[0] - iconSize / 2f);
            params.topMargin = top;
            iconView.setLayoutParams(params);
            iconView.setContentDescription(description);
            frame.addView(iconView);

            Glide.with(iconView).load(item.iconUrl).into(iconView);
        }
    }

    /** Removes every overlaid icon (all children except the chart at index 0) and cancels its Glide request. */
    private void clearIcons(FrameLayout frame) {
        for (int i = frame.getChildCount() - 1; i > 0; i--) {
            View child = frame.getChildAt(i);
            if (child instanceof ImageView) {
                Glide.with(frame.getContext()).clear(child);
                frame.removeViewAt(i);
            }
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemWeatherBinding binding;
        Runnable pendingIcons;
        View.OnLayoutChangeListener layoutListener;

        ViewHolder(ItemWeatherBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void cancelPendingIcons() {
            if (layoutListener != null) {
                binding.temperatureChart.removeOnLayoutChangeListener(layoutListener);
                layoutListener = null;
            }
            if (pendingIcons != null) {
                binding.temperatureChart.removeCallbacks(pendingIcons);
                pendingIcons = null;
            }
        }
    }
}
