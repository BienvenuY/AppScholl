package com.nexstudy.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.AppNotification;
import com.nexstudy.model.repository.StudentRepository;
import com.nexstudy.view.adapters.NotificationAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressWarnings("unchecked")
public class NotificationListController extends BaseAuthenticatedController {

    public static final String EXTRA_REFRESH_BADGE = "extra_refresh_badge";

    private StudentRepository studentRepository;
    private NotificationAdapter adapter;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        studentRepository = new StudentRepository();
        emptyView = findViewById(R.id.textNotificationsEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerNotifications);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter();
        adapter.setListener(this::onNotificationClicked);
        recycler.setAdapter(adapter);

        findViewById(R.id.buttonBackNotifications).setOnClickListener(v -> finish());
        loadNotifications();
    }

    private void loadNotifications() {
        studentRepository.fetchNotifications().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(NotificationListController.this, "Erreur chargement", Toast.LENGTH_SHORT)
                            .show();
                    return;
                }
                bindList(response.body());
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(NotificationListController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindList(Map<String, Object> body) {
        List<Map<String, Object>> raw = (List<Map<String, Object>>) body.get("items");
        List<AppNotification> list = new ArrayList<>();
        if (raw != null) {
            for (Map<String, Object> item : raw) {
                list.add(AppNotification.fromMap(item));
            }
        }
        adapter.submitList(list);
        emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void onNotificationClicked(AppNotification notification) {
        if (!notification.isRead()) {
            studentRepository
                    .markNotificationRead(notification.getId())
                    .enqueue(
                            new Callback<Map<String, Object>>() {
                                @Override
                                public void onResponse(
                                        Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                    notification.setRead(true);
                                    setResult(RESULT_OK);
                                }

                                @Override
                                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                    /* navigation anyway */
                                }
                            });
        }
        openNotificationTarget(notification);
    }

    private void openNotificationTarget(AppNotification notification) {
        String target = notification.getTarget();
        if (target == null) {
            target = "detail";
        }
        switch (target) {
            case "notes":
                startActivity(new Intent(this, NotesController.class));
                finish();
                return;
            case "ai":
                startActivity(new Intent(this, AiController.class));
                finish();
                return;
            case "messages":
                startActivity(new Intent(this, MessageController.class));
                finish();
                return;
            case "detail":
            default:
                Intent detail = new Intent(this, NotificationDetailController.class);
                detail.putExtra(NotificationDetailController.EXTRA_TITLE, notification.getTitle());
                detail.putExtra(NotificationDetailController.EXTRA_TIME, notification.getTimeLabel());
                detail.putExtra(NotificationDetailController.EXTRA_PREVIEW, notification.getPreview());
                detail.putExtra(NotificationDetailController.EXTRA_BODY, notification.getBody());
                startActivity(detail);
                break;
        }
    }
}
