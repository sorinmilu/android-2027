package ro.orliko.cameracapture;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_15";

    private TextView txtStatus;
    private ImageView imgPreview;

    private final ActivityResultLauncher<Void> takePreviewLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.TakePicturePreview(),
                    bitmap -> onPreviewResult(bitmap));

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            launchPreview();
                        } else {
                            txtStatus.setText(R.string.status_permission_denied);
                        }
                    });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtStatus = findViewById(R.id.txtStatus);
        imgPreview = findViewById(R.id.imgPreview);
        Button btnTakePreview = findViewById(R.id.btnTakePreview);

        btnTakePreview.setOnClickListener(v -> ensureCameraPermissionAndLaunch());
    }

    private void ensureCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchPreview();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchPreview() {
        takePreviewLauncher.launch(null);
    }

  /** Rezultat de la Activity Result API; poate fi null daca utilizatorul anuleaza. */
    private void onPreviewResult(@Nullable Bitmap bitmap) {
        if (bitmap == null) {
            txtStatus.setText(R.string.status_cancelled);
            return;
        }
        imgPreview.setImageBitmap(bitmap);
        txtStatus.setText(getString(
                R.string.status_success,
                bitmap.getWidth(),
                bitmap.getHeight()));
    }
}