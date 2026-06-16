package com.nexstudy.controller;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.nexstudy.R;
import com.nexstudy.model.network.SessionManager;
import com.nexstudy.model.repository.AuthRepository;
import com.nexstudy.util.BiometricLockHelper;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginController extends AppCompatActivity {
    private EditText inputEmail;
    private EditText inputPassword;
    private Button buttonLogin;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (SessionManager.isLoggedIn()) {
            BiometricLockHelper.markAppBackgrounded();
            BiometricLockHelper.showIfNeeded(this, this::openDashboardAndFinish);
            return;
        }

        authRepository = new AuthRepository();
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        inputEmail.setText("nathan@nexstudy.com.tn");
        inputPassword.setText("nexstudy123");
        buttonLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Email et mot de passe requis", Toast.LENGTH_SHORT).show();
            return;
        }

        buttonLogin.setEnabled(false);

        authRepository.login(email, password).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                buttonLogin.setEnabled(true);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(LoginController.this, "Echec authentification", Toast.LENGTH_SHORT).show();
                    return;
                }

                Object token = response.body().get("accessToken");
                Log.d("AUTH", "Token recu: " + token);

                if (token == null) {
                    Toast.makeText(LoginController.this, "Token manquant", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Sauvegarde token AVANT d'ouvrir le dashboard
                authRepository.saveToken(String.valueOf(token));
                SessionManager.setBiometricLockEnabled(true);
                BiometricLockHelper.unlock();
                Log.d("AUTH", "Token sauvegarde: " + SessionManager.getToken());

                openDashboardAndFinish();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                buttonLogin.setEnabled(true);
                Log.e("AUTH", "Erreur reseau: " + t.getMessage());
                Toast.makeText(LoginController.this, "Erreur reseau: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openDashboardAndFinish() {
        Intent intent = new Intent(LoginController.this, DashboardController.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}