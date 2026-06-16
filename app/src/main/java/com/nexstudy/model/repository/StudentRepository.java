package com.nexstudy.model.repository;

import com.nexstudy.model.network.ApiService;
import com.nexstudy.model.network.RetrofitClient;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;

public class StudentRepository {
    private final ApiService apiService;

    public StudentRepository() {
        this.apiService = RetrofitClient.getInstance().create(ApiService.class);
    }

    public Call<Map<String, Object>> fetchDashboard() {
        return apiService.getDashboard();
    }

    public Call<Map<String, Object>> fetchNotifications() {
        return apiService.getNotifications();
    }

    public Call<Map<String, Object>> markNotificationRead(String notificationId) {
        return apiService.markNotificationRead(notificationId);
    }

    public Call<Map<String, Object>> fetchNotes() {
        return apiService.getNotes();
    }

    public Call<Map<String, Object>> fetchAbsences() {
        return apiService.getAbsences();
    }

    public Call<Map<String, Object>> fetchMessages() {
        return apiService.getMessages();
    }

    public Call<Map<String, Object>> fetchProfile() {
        return apiService.getProfile();
    }

    public Call<Map<String, Object>> fetchSchedule() {
        return apiService.getSchedule();
    }

    public Call<Map<String, Object>> fetchAiPrediction() {
        return apiService.getAiPrediction();
    }

    public Call<Map<String, Object>> simulateAverage(Map<String, Object> gradesByModuleId) {
        Map<String, Object> body = new HashMap<>();
        body.put("grades", gradesByModuleId);
        return apiService.simulateAverage(body);
    }

    public Call<Map<String, Object>> fetchStageChecklist() {
        return apiService.getStageChecklist();
    }

    public Call<Map<String, Object>> updateStageChecklist(java.util.List<String> checkedIds) {
        Map<String, Object> body = new HashMap<>();
        body.put("checkedIds", checkedIds);
        return apiService.updateStageChecklist(body);
    }

    public Call<Map<String, Object>> postSuggestion(String title, String message) {
        Map<String, String> body = new HashMap<>();
        body.put("title", title);
        body.put("message", message);
        return apiService.postSuggestion(body);
    }

    public Call<Map<String, Object>> postReclamation(String moduleId, String moduleName, String message) {
        Map<String, String> body = new HashMap<>();
        body.put("moduleId", moduleId);
        body.put("moduleName", moduleName);
        body.put("message", message);
        return apiService.postReclamation(body);
    }
}
