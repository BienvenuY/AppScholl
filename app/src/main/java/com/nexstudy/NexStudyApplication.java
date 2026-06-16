package com.nexstudy;

import android.app.Application;

import androidx.annotation.NonNull;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.nexstudy.model.network.SessionManager;
import com.nexstudy.util.BiometricLockHelper;

public class NexStudyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SessionManager.init(this);
        AppCompatDelegate.setDefaultNightMode(
                SessionManager.isDarkThemePreferred()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);

        ProcessLifecycleOwner.get()
                .getLifecycle()
                .addObserver(
                        new DefaultLifecycleObserver() {
                            @Override
                            public void onStop(@NonNull LifecycleOwner owner) {
                                BiometricLockHelper.markAppBackgrounded();
                            }
                        });
    }
}
