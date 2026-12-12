package ro.orliko.biometric;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.Date;
import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {

    public static final String LOG_TAG = "ORLIKO_16";

    private final StringBuilder log = new StringBuilder();
    private TextView txtBiometricLog;
    private BiometricPrompt biometricPrompt;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtBiometricLog = findViewById(R.id.txtBiometricLog);
        Button btnAuthenticate = findViewById(R.id.btnAuthenticate);

        Executor executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                appendLog("onAuthenticationError code=" + errorCode + " msg=" + errString);
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                appendLog("onAuthenticationSucceeded");
            }

            @Override
            public void onAuthenticationFailed() {
                appendLog("onAuthenticationFailed (nu este fatal)");
            }
        });

        btnAuthenticate.setOnClickListener(v -> startBiometricFlow());
        refreshLogView();
    }

    private void startBiometricFlow() {
        int authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG;
        BiometricManager manager = BiometricManager.from(this);
        int can = manager.canAuthenticate(authenticators);

        appendLog("BiometricManager.canAuthenticate(BIOMETRIC_STRONG)=" + can
                + " (" + canAuthenticateLabel(can) + ")");

        if (can != BiometricManager.BIOMETRIC_SUCCESS) {
            appendLog("Hint: pe emulator inscrieti amprenta in Settings -> Security.");
        }

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(R.string.prompt_title))
                .setSubtitle(getString(R.string.prompt_subtitle))
                .setNegativeButtonText(getString(R.string.prompt_negative))
                .setAllowedAuthenticators(authenticators)
                .build();

        appendLog("BiometricPrompt.authenticate(...)");
        biometricPrompt.authenticate(promptInfo);
    }

    private static String canAuthenticateLabel(int code) {
        return switch (code) {
            case BiometricManager.BIOMETRIC_SUCCESS -> "BIOMETRIC_SUCCESS";
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "BIOMETRIC_ERROR_NO_HARDWARE";
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "BIOMETRIC_ERROR_HW_UNAVAILABLE";
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "BIOMETRIC_ERROR_NONE_ENROLLED";
            case BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED ->
                    "BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED";
            case BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> "BIOMETRIC_ERROR_UNSUPPORTED";
            case BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> "BIOMETRIC_STATUS_UNKNOWN";
            default -> "code_" + code;
        };
    }

    private void appendLog(String line) {
        String time = DateFormat.format("HH:mm:ss", new Date()).toString();
        log.append(time).append("  ").append(line).append('\n');
        refreshLogView();
    }

    private void refreshLogView() {
        txtBiometricLog.setText(log.length() == 0
                ? getString(R.string.log_idle)
                : log.toString());
    }
}