package com.nexstudy.controller;

import android.content.Intent;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.nexstudy.R;
import com.nexstudy.model.network.SessionManager;
import com.nexstudy.util.BiometricLockHelper;
import com.nexstudy.view.BottomNavHelper;

public abstract class BaseAuthenticatedController extends AppCompatActivity {

    private boolean biometricCheckedThisResume;

    @Override
    protected void onResume() {
        super.onResume();
        biometricCheckedThisResume = false;
        if (!SessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        requestBiometricIfNeeded();
    }

    private void requestBiometricIfNeeded() {
        if (biometricCheckedThisResume) {
            return;
        }
        biometricCheckedThisResume = true;
        BiometricLockHelper.showIfNeeded(
                this,
                () -> {
                    /* contenu deja visible */
                });
    }

    protected void ensureAuthenticated() {
        if (!SessionManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    protected boolean handleUnauthorizedResponse(int code) {
        if (code == 401) {
            SessionManager.clear();
            redirectToLogin();
            return true;
        }
        return false;
    }

    protected void redirectToLogin() {
        Intent intent = new Intent(this, LoginController.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    protected void wireMainNav(BottomNavHelper.Tab activeTab) {
        BottomNavHelper.bind(this, activeTab);
        View home = findViewById(R.id.navHome);
        View ai = findViewById(R.id.navAi);
        View notes = findViewById(R.id.navNotes);
        View messages = findViewById(R.id.navMessages);
        View profile = findViewById(R.id.navProfile);
        if (home != null) {
            home.setOnClickListener(v -> navigateTo(DashboardController.class));
        }
        if (ai != null) {
            ai.setOnClickListener(v -> navigateTo(AiController.class));
        }
        if (notes != null) {
            notes.setOnClickListener(v -> navigateTo(NotesController.class));
        }
        if (messages != null) {
            messages.setOnClickListener(v -> navigateTo(MessageController.class));
        }
        if (profile != null) {
            profile.setOnClickListener(v -> navigateTo(ProfileController.class));
        }
    }

    protected void navigateTo(Class<?> target) {
        if (target == getClass()) {
            return;
        }
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
