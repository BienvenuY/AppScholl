package com.nexstudy.model.repository;

import com.nexstudy.model.network.ApiService;
import com.nexstudy.model.network.RetrofitClient;
import com.nexstudy.model.network.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;

public class AuthRepository {
    private final ApiService apiService;

    public AuthRepository() {
        this.apiService = RetrofitClient.getInstance().create(ApiService.class);
    }

    public Call<Map<String, Object>> login(String email, String password) {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", email);
        credentials.put("password", password);
        return apiService.login(credentials);
    }

    public void saveToken(String token) {
        SessionManager.saveToken(token);
    }
}
