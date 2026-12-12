package ro.makore.akrilki_08.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.utils.Transformer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ro.makore.akrilki_08.R;
import ro.makore.akrilki_08.WeatherDetailActivity;
import ro.makore.akrilki_08.model.DailyWeatherItem;
import ro.makore.akrilki_08.model.WeatherItem;

public class DailyWeatherAdapter extends RecyclerView.Adapter<DailyWeatherAdapter.DailyWeatherViewHolder> {

    private static final String ICON_TAG = "weather_icon";

    private final Context context;
    private final List<DailyWeatherItem> dailyWeatherItemList;

    public DailyWeatherAdapter(Context context, List<DailyWeatherItem> dailyWeatherItemList) {
        this.context = context;
        this.dailyWeatherItemList = dailyWeatherItemList;
    }

    public void updateData(List<DailyWeatherItem> dailyWeatherItemList) {
        this.dailyWeatherItemList.clear();
        this.dailyWeatherItemList.addAll(dailyWeatherItemList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DailyWeatherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_daily_weather, parent, false);
        return new DailyWeatherViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DailyWeatherViewHolder holder, int position) {
        DailyWeatherItem dailyItem = dailyWeatherItemList.get(position);
        List<WeatherItem> hourlyData = dailyItem.getHourlyData();
        if (hourlyData == null || hourlyData.isEmpty()) {
            return;
        }

        if (position == 0) {
            String cityCountry = dailyItem.getCityName();
            if (dailyItem.getCountry() != null && !dailyItem.getCountry().isEmpty()) {
                cityCountry += ", " + dailyItem.getCountry();
            }
            holder.cityTextView.setText(cityCountry);
            holder.cityTextView.setVisibility(View.VISIBLE);
        } else {
            holder.cityTextView.setVisibility(View.GONE);
        }

        holder.dateTextView.setText(formatDate(dailyItem.getDate()));
        setupLineChart(holder.lineChart, hourlyData);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, WeatherDetailActivity.class);
            intent.putExtra(WeatherDetailActivity.EXTRA_WEATHER_ITEM, hourlyData.get(0));
            context.startActivity(intent);
        });
    }

    private void setupLineChart(LineChart lineChart, List<WeatherItem> hourlyData) {
        List<Entry> entries = new ArrayList<>();
        List<String> iconUrls = new ArrayList<>();

        for (int i = 0; i < hourlyData.size(); i++) {
            WeatherItem item = hourlyData.get(i);
            entries.add(new Entry(i, (float) item.getTemperature()));
            iconUrls.add(item.getIconUrl() != null ? item.getIconUrl() : "");
        }

        LineDataSet dataSet = new LineDataSet(entries, context.getString(R.string.chart_temperature));
        dataSet.setColor(Color.parseColor("#2196F3"));
        dataSet.setLineWidth(3f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(true);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);
        dataSet.setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format(Locale.US, "%.0f°", value);
            }
        });
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#2196F3"));
        dataSet.setFillAlpha(128);

        List<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(dataSet);
        lineChart.setData(new LineData(dataSets));

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setEnabled(false);
        lineChart.getAxisLeft().setEnabled(false);
        lineChart.getAxisRight().setEnabled(false);

        lineChart.getDescription().setEnabled(false);
        lineChart.getLegend().setEnabled(false);
        lineChart.setTouchEnabled(false);
        lineChart.setDragEnabled(false);
        lineChart.setScaleEnabled(false);
        lineChart.setPinchZoom(false);
        lineChart.setDrawGridBackground(false);
        lineChart.setBackgroundColor(Color.TRANSPARENT);
        lineChart.setExtraOffsets(20f, 20f, 20f, 60f);
        lineChart.invalidate();

        lineChart.post(() -> overlayIconsOnChart(lineChart, entries, iconUrls));
    }

    private void overlayIconsOnChart(LineChart lineChart, List<Entry> entries, List<String> iconUrls) {
        ViewGroup parent = (ViewGroup) lineChart.getParent();
        if (!(parent instanceof FrameLayout) || lineChart.getData() == null) {
            return;
        }

        FrameLayout frameLayout = (FrameLayout) parent;
        for (int i = frameLayout.getChildCount() - 1; i >= 0; i--) {
            View child = frameLayout.getChildAt(i);
            if (ICON_TAG.equals(child.getTag())) {
                frameLayout.removeViewAt(i);
            }
        }

        ILineDataSet dataSet = lineChart.getData().getDataSetByIndex(0);
        if (dataSet == null) {
            return;
        }

        Transformer transformer = lineChart.getTransformer(dataSet.getAxisDependency());
        int iconSize = (int) (context.getResources().getDisplayMetrics().density * 40);
        int iconSpacing = (int) (context.getResources().getDisplayMetrics().density * 8);

        for (int i = 0; i < entries.size() && i < iconUrls.size(); i++) {
            Entry entry = entries.get(i);
            String iconUrl = iconUrls.get(i);
            if (iconUrl == null || iconUrl.isEmpty()) {
                continue;
            }

            float[] point = new float[]{entry.getX(), entry.getY()};
            transformer.pointValuesToPixel(point);

            float xPos = point[0];
            float yPos = lineChart.getHeight() - iconSize - iconSpacing;
            if (yPos + iconSize > frameLayout.getHeight()) {
                yPos = Math.max(0, frameLayout.getHeight() - iconSize - iconSpacing);
            }
            if (xPos < iconSize / 2f) {
                xPos = iconSize / 2f;
            } else if (xPos > frameLayout.getWidth() - iconSize / 2f) {
                xPos = frameLayout.getWidth() - iconSize / 2f;
            }

            ImageView iconView = new ImageView(context);
            iconView.setTag(ICON_TAG);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(iconSize, iconSize);
            params.leftMargin = (int) (xPos - iconSize / 2f);
            params.topMargin = (int) yPos;
            iconView.setLayoutParams(params);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            frameLayout.addView(iconView);

            Glide.with(context)
                    .load(iconUrl)
                    .override(iconSize, iconSize)
                    .into(iconView);
        }
    }

    private String formatDate(String dateStr) {
        try {
            org.threeten.bp.LocalDate date = org.threeten.bp.LocalDate.parse(dateStr);
            org.threeten.bp.format.DateTimeFormatter formatter =
                    org.threeten.bp.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US);
            return date.format(formatter);
        } catch (Exception e) {
            return dateStr;
        }
    }

    @Override
    public int getItemCount() {
        return dailyWeatherItemList.size();
    }

    public static class DailyWeatherViewHolder extends RecyclerView.ViewHolder {
        private final TextView cityTextView;
        private final TextView dateTextView;
        private final LineChart lineChart;

        public DailyWeatherViewHolder(View itemView) {
            super(itemView);
            cityTextView = itemView.findViewById(R.id.city_name);
            dateTextView = itemView.findViewById(R.id.date_text);
            lineChart = itemView.findViewById(R.id.temperature_chart);
        }
    }
}
