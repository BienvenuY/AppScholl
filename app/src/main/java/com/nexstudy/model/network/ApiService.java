package com.nexstudy.model.network;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    @POST("auth/login")
    Call<Map<String, Object>> login(@Body Map<String, String> credentials);

    @GET("student/dashboard")
    Call<Map<String, Object>> getDashboard();

    @GET("student/notifications")
    Call<Map<String, Object>> getNotifications();

    @POST("student/notifications/{id}/read")
    Call<Map<String, Object>> markNotificationRead(@Path("id") String id);

    @GET("student/notes")
    Call<Map<String, Object>> getNotes();

    @GET("student/absences")
    Call<Map<String, Object>> getAbsences();

    @GET("student/messages")
    Call<Map<String, Object>> getMessages();

    @GET("student/profile")
    Call<Map<String, Object>> getProfile();

    @GET("student/schedule")
    Call<Map<String, Object>> getSchedule();

    @GET("student/ai")
    Call<Map<String, Object>> getAiPrediction();

    @POST("student/ai/simulate-average")
    Call<Map<String, Object>> simulateAverage(@Body Map<String, Object> body);

    @GET("student/ai/stage-checklist")
    Call<Map<String, Object>> getStageChecklist();

    @POST("student/ai/stage-checklist")
    Call<Map<String, Object>> updateStageChecklist(@Body Map<String, Object> body);

    @POST("student/suggestions")
    Call<Map<String, Object>> postSuggestion(@Body Map<String, String> body);

    @POST("student/reclamations")
    Call<Map<String, Object>> postReclamation(@Body Map<String, String> body);
}
