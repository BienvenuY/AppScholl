package com.nexstudy.controller;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Outline;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.nexstudy.R;
import com.nexstudy.model.network.SessionManager;
import com.nexstudy.model.repository.StudentRepository;
import com.nexstudy.util.ProfilePhotoStorage;
import com.nexstudy.view.BottomNavHelper;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressWarnings("unchecked")
public class ProfileController extends BaseAuthenticatedController {
    private StudentRepository studentRepository;
    private SwitchCompat switchIaRealtime;
    private SwitchCompat switchNotesNotif;
    private SwitchCompat switchTheme;
    private SwitchCompat switchBiometricLock;
    private ImageView imageProfileAvatar;
    private ActivityResultLauncher<String> pickPhotoLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        studentRepository = new StudentRepository();

        switchIaRealtime = findViewById(R.id.switchIaRealtime);
        switchNotesNotif = findViewById(R.id.switchNotesNotif);
        switchTheme = findViewById(R.id.switchTheme);
        switchBiometricLock = findViewById(R.id.switchBiometricLock);
        imageProfileAvatar = findViewById(R.id.imageProfileAvatar);

        setupAvatarPicker();
        setupSwitches();
        wireMainNav(BottomNavHelper.Tab.PROFILE);

        findViewById(R.id.buttonModifyProfile).setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
        findViewById(R.id.rowAbout).setOnClickListener(v -> Toast.makeText(this, R.string.profile_about_sub, Toast.LENGTH_SHORT).show());

        findViewById(R.id.buttonLogout).setOnClickListener(v -> {
            ProfilePhotoStorage.delete(this);
            SessionManager.clear();
            Intent intent = new Intent(ProfileController.this, LoginController.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        loadProfileData();
    }

    private void setupAvatarPicker() {
        imageProfileAvatar.post(() -> roundAvatar(imageProfileAvatar));
        loadAvatarIntoView();

        pickPhotoLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.GetContent(),
                        uri -> {
                            if (uri == null) {
                                return;
                            }
                            if (ProfilePhotoStorage.saveFromUri(this, uri)) {
                                loadAvatarIntoView();
                                Toast.makeText(this, R.string.profile_avatar_toast_saved, Toast.LENGTH_SHORT)
                                        .show();
                            } else {
                                Toast.makeText(this, "Impossible d'enregistrer la photo", Toast.LENGTH_SHORT)
                                        .show();
                            }
                        });

        View avatarTarget = findViewById(R.id.frameProfileAvatar);
        avatarTarget.setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
    }

    private void roundAvatar(ImageView avatar) {
        int w = avatar.getWidth();
        int h = avatar.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        avatar.setClipToOutline(true);
        avatar.setOutlineProvider(
                new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        int side = Math.min(view.getWidth(), view.getHeight());
                        int left = (view.getWidth() - side) / 2;
                        int top = (view.getHeight() - side) / 2;
                        outline.setOval(left, top, left + side, top + side);
                    }
                });
        avatar.invalidateOutline();
    }

    private void loadAvatarIntoView() {
        Bitmap bitmap = ProfilePhotoStorage.loadBitmap(this);
        if (bitmap != null) {
            imageProfileAvatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageProfileAvatar.setImageBitmap(bitmap);
            imageProfileAvatar.clearColorFilter();
        } else {
            imageProfileAvatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageProfileAvatar.setImageResource(R.drawable.ic_launcher_foreground);
        }
        imageProfileAvatar.post(() -> roundAvatar(imageProfileAvatar));
    }

    private void setupSwitches() {
        switchIaRealtime.setChecked(SessionManager.isNotifIaEnabled());
        switchIaRealtime.setOnCheckedChangeListener((b, checked) -> SessionManager.setNotifIaEnabled(checked));

        switchNotesNotif.setChecked(SessionManager.isNotifNotesEnabled());
        switchNotesNotif.setOnCheckedChangeListener((b, checked) -> SessionManager.setNotifNotesEnabled(checked));

        switchBiometricLock.setChecked(SessionManager.isBiometricLockEnabled());
        switchBiometricLock.setOnCheckedChangeListener(
                (b, checked) -> SessionManager.setBiometricLockEnabled(checked));

        switchTheme.setOnCheckedChangeListener(null);
        switchTheme.setChecked(SessionManager.isDarkThemePreferred());
        switchTheme.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    SessionManager.setDarkThemePreferred(isChecked);
                    AppCompatDelegate.setDefaultNightMode(
                            isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
                    recreate();
                });
    }

    private void loadProfileData() {
        studentRepository.fetchProfile().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ProfileController.this, "Erreur chargement profil", Toast.LENGTH_SHORT).show();
                    return;
                }
                bindProfile(response.body());
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(ProfileController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindProfile(Map<String, Object> body) {
        Map<String, Object> student = (Map<String, Object>) body.get("student");
        Map<String, Object> personalInfo = (Map<String, Object>) body.get("personalInfo");
        Map<String, Object> settings = (Map<String, Object>) body.get("settings");

        if (student != null) {
            ((TextView) findViewById(R.id.textProfileName)).setText(String.valueOf(student.get("fullName")));
            ((TextView) findViewById(R.id.textProfileMatricule)).setText(String.valueOf(student.get("matricule")));
            ((TextView) findViewById(R.id.textProfileEmail)).setText(String.valueOf(student.get("email")));
            Object moyenne = student.get("moyenne");
            ((TextView) findViewById(R.id.textStatAvgBig)).setText(moyenne != null ? String.valueOf(moyenne) : "–");
            ((TextView) findViewById(R.id.textStatRankBig)).setText(String.valueOf(student.get("classement")));
        }

        if (personalInfo != null) {
            Object birth = personalInfo.get("dateNaissance");
            if (birth != null) {
                ((TextView) findViewById(R.id.textDateNaissance)).setText(String.valueOf(birth));
            }
            ((TextView) findViewById(R.id.textCin)).setText(String.valueOf(personalInfo.get("cin")));
            ((TextView) findViewById(R.id.textNationalite)).setText(String.valueOf(personalInfo.get("nationalite")));
            ((TextView) findViewById(R.id.textTelephone)).setText(String.valueOf(personalInfo.get("telephone")));
            ((TextView) findViewById(R.id.textAdresse)).setText(String.valueOf(personalInfo.get("adresse")));
        }

        int aiPct = 76;
        if (settings != null && settings.get("nexStudyAiScorePercent") instanceof Number) {
            aiPct = ((Number) settings.get("nexStudyAiScorePercent")).intValue();
        }
        ((TextView) findViewById(R.id.textStatAiBig)).setText(aiPct + "%");
    }
}
