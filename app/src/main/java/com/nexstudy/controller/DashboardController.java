package com.nexstudy.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.Module;
import com.nexstudy.model.ModuleParser;
import com.nexstudy.model.repository.StudentRepository;
import com.nexstudy.view.BottomNavHelper;
import com.nexstudy.view.adapters.ModuleAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardController extends BaseAuthenticatedController {

    private static final int REQUEST_NOTIFICATIONS = 1001;

    private RecyclerView modulesRecyclerView;
    private ModuleAdapter moduleAdapter;
    private StudentRepository studentRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        studentRepository = new StudentRepository();
        modulesRecyclerView = findViewById(R.id.recyclerModules);
        modulesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        moduleAdapter = new ModuleAdapter();
        modulesRecyclerView.setAdapter(moduleAdapter);

        findViewById(R.id.buttonNotifications)
                .setOnClickListener(
                        v ->
                                startActivityForResult(
                                        new Intent(this, NotificationListController.class),
                                        REQUEST_NOTIFICATIONS));

        wireMainNav(BottomNavHelper.Tab.HOME);
        loadDashboardData();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_NOTIFICATIONS && resultCode == RESULT_OK) {
            refreshNotificationBadge();
        }
    }

    private void refreshNotificationBadge() {
        studentRepository.fetchNotifications().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    bindNotifications(response.body());
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                /* ignore */
            }
        });
    }

    private void loadDashboardData() {
        studentRepository.fetchDashboard().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(DashboardController.this, "Erreur chargement dashboard", Toast.LENGTH_SHORT).show();
                    return;
                }
                Map<String, Object> body = response.body();
                bindStudentGreeting(body);
                bindNotifications(body);
                bindAiCard(body);
                bindMetrics(body);
                bindAlert(body);
                bindModules(body);
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(DashboardController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void bindStudentGreeting(Map<String, Object> body) {
        Map<String, Object> student = (Map<String, Object>) body.get("student");
        if (student == null) {
            return;
        }
        Object full = student.get("fullName");
        String line = full != null ? "👋 " + full : "👋";
        ((TextView) findViewById(R.id.textGreetingName)).setText(line);
    }

    @SuppressWarnings("unchecked")
    private void bindNotifications(Map<String, Object> body) {
        Object notifications = body.get("notifications");
        TextView badge = findViewById(R.id.textNotifBadge);
        if (badge == null) {
            return;
        }
        int unread = 0;
        if (notifications instanceof Map) {
            Object count = ((Map<String, Object>) notifications).get("unread");
            if (count instanceof Number) {
                unread = ((Number) count).intValue();
            } else if (count != null) {
                try {
                    unread = Integer.parseInt(String.valueOf(count));
                } catch (NumberFormatException ignored) {
                    unread = 0;
                }
            }
        }
        if (unread <= 0) {
            badge.setVisibility(View.GONE);
            return;
        }
        badge.setVisibility(View.VISIBLE);
        badge.setText(String.valueOf(unread));
    }

    @SuppressWarnings("unchecked")
    private void bindAiCard(Map<String, Object> body) {
        Map<String, Object> ai = (Map<String, Object>) body.get("ai");
        if (ai == null) {
            return;
        }
        Object score = ai.get("successScore");
        if (score != null) {
            ((TextView) findViewById(R.id.textAiScorePercent)).setText(score + "%");
        }
        Object baseline = ai.get("baseline");
        if (baseline != null) {
            ((TextView) findViewById(R.id.textAiBaseline)).setText(String.valueOf(baseline));
        }
        Object model = ai.get("modelFile");
        Object conf = ai.get("confidencePercent");
        if (model != null && conf != null) {
            ((TextView) findViewById(R.id.textAiModelLine)).setText(model + " · conf: " + conf + "%");
        }
    }

    @SuppressWarnings("unchecked")
    private void bindMetrics(Map<String, Object> body) {
        Map<String, Object> metrics = (Map<String, Object>) body.get("metrics");
        if (metrics == null) {
            return;
        }
        Object moyenne = metrics.get("moyenne");
        if (moyenne != null) {
            ((TextView) findViewById(R.id.textMetricMoyenne)).setText(String.valueOf(moyenne));
        }
        Object abs = metrics.get("absences");
        if (abs != null) {
            ((TextView) findViewById(R.id.textMetricAbsences)).setText(String.valueOf(abs));
        }
        Object sem = metrics.get("semestre");
        if (sem != null) {
            ((TextView) findViewById(R.id.textMetricSemestre)).setText(String.valueOf(sem));
        }
    }

    @SuppressWarnings("unchecked")
    private void bindAlert(Map<String, Object> body) {
        Map<String, Object> alert = (Map<String, Object>) body.get("alert");
        View card = findViewById(R.id.cardAlertRisk);
        if (alert == null || card == null) {
            return;
        }
        Object visible = alert.get("visible");
        boolean show = Boolean.TRUE.equals(visible);
        card.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show) {
            return;
        }
        TextView title = findViewById(R.id.textAlertTitle);
        TextView detail = findViewById(R.id.textAlertBody);
        if (title != null) {
            title.setText(String.valueOf(alert.get("title")));
        }
        if (detail != null) {
            Object grade = alert.get("currentGrade");
            Object risk = alert.get("riskPercent");
            Object message = alert.get("message");
            StringBuilder sb = new StringBuilder();
            if (grade != null) {
                sb.append("Note actuelle : ").append(grade).append("/20. ");
            }
            if (risk != null) {
                sb.append("L'IA predit ").append(risk).append("% de risque de rattrapage. ");
            }
            if (message != null) {
                sb.append(String.valueOf(message));
            }
            detail.setText(sb.toString());
        }
    }

    @SuppressWarnings("unchecked")
    private void bindModules(Map<String, Object> body) {
        List<Map<String, Object>> modulesRaw = (List<Map<String, Object>>) body.get("modules");
        if (modulesRaw == null) {
            return;
        }
        List<Module> modules = new ArrayList<>();
        for (Map<String, Object> item : modulesRaw) {
            modules.add(ModuleParser.fromMap(item));
        }
        moduleAdapter.submitList(modules);
    }
}
