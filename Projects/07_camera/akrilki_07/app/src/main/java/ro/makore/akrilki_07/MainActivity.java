package ro.makore.akrilki_07;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraInfoUnavailableException;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.util.concurrent.ExecutionException;

import ro.makore.akrilki_07.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ImageCapture imageCapture;
    @Nullable
    private ProcessCameraProvider cameraProvider;

    private int lensFacing = CameraSelector.LENS_FACING_BACK;
    private int flashMode = ImageCapture.FLASH_MODE_OFF;
    private boolean captureInProgress;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    startCamera();
                } else {
                    Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        updateFlashButtonText();

        binding.btnSwitchCamera.setOnClickListener(v -> switchCamera());
        binding.btnTakePicture.setOnClickListener(v -> takePicture());
        binding.btnFlashMode.setOnClickListener(v -> toggleFlashMode());

        if (hasCameraPermission()) {
            startCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, R.string.camera_start_failed, Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraUseCases() {
        if (cameraProvider == null) {
            return;
        }

        cameraProvider.unbindAll();

        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

        imageCapture = new ImageCapture.Builder()
                .setFlashMode(flashMode)
                .build();

        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build();

        try {
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, R.string.camera_start_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void switchCamera() {
        if (cameraProvider == null) {
            return;
        }

        int nextFacing = (lensFacing == CameraSelector.LENS_FACING_BACK)
                ? CameraSelector.LENS_FACING_FRONT
                : CameraSelector.LENS_FACING_BACK;

        CameraSelector nextSelector = new CameraSelector.Builder()
                .requireLensFacing(nextFacing)
                .build();

        try {
            if (!cameraProvider.hasCamera(nextSelector)) {
                Toast.makeText(this, R.string.no_front_camera, Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (CameraInfoUnavailableException e) {
            Toast.makeText(this, R.string.no_front_camera, Toast.LENGTH_SHORT).show();
            return;
        }

        lensFacing = nextFacing;
        bindCameraUseCases();
    }

    private void toggleFlashMode() {
        if (flashMode == ImageCapture.FLASH_MODE_OFF) {
            flashMode = ImageCapture.FLASH_MODE_AUTO;
        } else if (flashMode == ImageCapture.FLASH_MODE_AUTO) {
            flashMode = ImageCapture.FLASH_MODE_ON;
        } else {
            flashMode = ImageCapture.FLASH_MODE_OFF;
        }

        if (imageCapture != null) {
            imageCapture.setFlashMode(flashMode);
        }
        updateFlashButtonText();
    }

    private void updateFlashButtonText() {
        int labelRes;
        if (flashMode == ImageCapture.FLASH_MODE_AUTO) {
            labelRes = R.string.flash_auto;
        } else if (flashMode == ImageCapture.FLASH_MODE_ON) {
            labelRes = R.string.flash_on;
        } else {
            labelRes = R.string.flash_off;
        }
        binding.btnFlashMode.setText(labelRes);
    }

    private void takePicture() {
        if (imageCapture == null) {
            return;
        }
        if (captureInProgress) {
            Toast.makeText(this, R.string.capture_in_progress, Toast.LENGTH_SHORT).show();
            return;
        }

        File picturesDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (picturesDir == null) {
            Toast.makeText(this, R.string.output_dir_unavailable, Toast.LENGTH_SHORT).show();
            return;
        }

        File outputDirectory = new File(picturesDir, "CameraApp");
        if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
            Toast.makeText(this, R.string.output_dir_unavailable, Toast.LENGTH_SHORT).show();
            return;
        }

        File photoFile = new File(outputDirectory, "image_" + System.currentTimeMillis() + ".jpg");
        ImageCapture.OutputFileOptions outputOptions =
                new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        captureInProgress = true;
        imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                        captureInProgress = false;
                        Toast.makeText(
                                MainActivity.this,
                                getString(R.string.image_saved, photoFile.getAbsolutePath()),
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        captureInProgress = false;
                        Toast.makeText(
                                MainActivity.this,
                                getString(R.string.image_save_failed, exception.getMessage()),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }
}
