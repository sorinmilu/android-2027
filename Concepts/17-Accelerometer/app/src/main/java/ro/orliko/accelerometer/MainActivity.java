package ro.orliko.accelerometer;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * Concept #17 — accelerometru elementar: SensorManager + SensorEventListener.
 * Înregistrare doar în onResume; #46–#48 (Weather) extind descoperirea și alte senzori.
 */
public class MainActivity extends AppCompatActivity implements SensorEventListener {

    public static final String LOG_TAG = "ORLIKO_17";

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView txtX;
    private TextView txtY;
    private TextView txtZ;
    private TextView txtTimestamp;
    private TextView txtStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtX = findViewById(R.id.txtX);
        txtY = findViewById(R.id.txtY);
        txtZ = findViewById(R.id.txtZ);
        txtTimestamp = findViewById(R.id.txtTimestamp);
        txtStatus = findViewById(R.id.txtStatus);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        if (accelerometer == null) {
            txtStatus.setVisibility(View.VISIBLE);
            txtStatus.setText(R.string.sensor_unavailable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            txtStatus.setVisibility(View.GONE);
            sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        sensorManager.unregisterListener(this);
        if (accelerometer != null) {
            txtStatus.setVisibility(View.VISIBLE);
            txtStatus.setText(R.string.sensor_paused);
        }
        super.onPause();
    }

    @Override
    public void onSensorChanged(@NonNull SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        txtX.setText(String.format(Locale.US, "%.3f", x));
        txtY.setText(String.format(Locale.US, "%.3f", y));
        txtZ.setText(String.format(Locale.US, "%.3f", z));
        txtTimestamp.setText(String.format(Locale.US, "%d", event.timestamp));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Nu e subiectul lecției #17.
    }
}