package com.nexstudy.util;

import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.nexstudy.R;
import com.nexstudy.model.network.SessionManager;

import java.util.concurrent.Executor;

public final class BiometricLockHelper {

    private static boolean lockedAfterBackground = false;
    private static boolean prompting = false;

    private BiometricLockHelper() {}

    public static void markAppBackgrounded() {
        if (SessionManager.isLoggedIn() && SessionManager.isBiometricLockEnabled()) {
            lockedAfterBackground = true;
        }
    }

    public static boolean needsUnlock() {
        return lockedAfterBackground;
    }

    public static void unlock() {
        lockedAfterBackground = false;
        prompting = false;
    }

    public static void showIfNeeded(@NonNull AppCompatActivity activity, @NonNull Runnable onSuccess) {
        if (!SessionManager.isBiometricLockEnabled() || !lockedAfterBackground) {
            onSuccess.run();
            return;
        }
        if (prompting) {
            return;
        }
        int can = BiometricManager.from(activity).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG);
        if (can != BiometricManager.BIOMETRIC_SUCCESS) {
            can = BiometricManager.from(activity).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK);
        }
        if (can != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(activity, R.string.biometric_not_available, Toast.LENGTH_LONG).show();
            unlock();
            onSuccess.run();
            return;
        }

        prompting = true;
        Executor executor = ContextCompat.getMainExecutor(activity);
        BiometricPrompt prompt =
                new BiometricPrompt(
                        activity,
                        executor,
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(
                                    @NonNull BiometricPrompt.AuthenticationResult result) {
                                unlock();
                                onSuccess.run();
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                                prompting = false;
                                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED
                                        && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                                    Toast.makeText(activity, errString, Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onAuthenticationFailed() {
                                Toast.makeText(
                                                activity,
                                                "Empreinte non reconnue, reessayez",
                                                Toast.LENGTH_SHORT)
                                        .show();
                            }
                        });

        BiometricPrompt.PromptInfo info =
                new BiometricPrompt.PromptInfo.Builder()
                        .setTitle(activity.getString(R.string.biometric_prompt_title))
                        .setSubtitle(activity.getString(R.string.biometric_prompt_subtitle))
                        .setNegativeButtonText(activity.getString(R.string.ai_dialog_close))
                        .build();
        prompt.authenticate(info);
    }
}
