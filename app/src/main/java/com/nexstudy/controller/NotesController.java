package com.nexstudy.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.Module;
import com.nexstudy.model.ModuleParser;
import com.nexstudy.model.repository.StudentRepository;
import com.nexstudy.view.BottomNavHelper;
import com.nexstudy.view.adapters.AbsenceTileAdapter;
import com.nexstudy.view.adapters.ModuleAdapter;
import com.nexstudy.view.adapters.ScheduleDayAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressWarnings("unchecked")
public class NotesController extends BaseAuthenticatedController {

    private StudentRepository studentRepository;
    private ModuleAdapter moduleAdapter;
    private AbsenceTileAdapter absenceTileAdapter;
    private ScheduleDayAdapter scheduleDayAdapter;

    private View panelNotes;
    private View panelAbsences;
    private RecyclerView recyclerSchedule;
    private TextView tabBtnNotes;
    private TextView tabBtnAbsences;
    private TextView tabBtnEmploi;
    private TextView badgeSemester;
    private TextView textAbsencesSubtitle;

    private String semesterLabel = "S4";
    private final ArrayList<Map<String, Object>> modulesRaw = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);
        studentRepository = new StudentRepository();

        panelNotes = findViewById(R.id.panelNotes);
        panelAbsences = findViewById(R.id.panelAbsences);
        recyclerSchedule = findViewById(R.id.recyclerSchedule);
        tabBtnNotes = findViewById(R.id.tabBtnNotes);
        tabBtnAbsences = findViewById(R.id.tabBtnAbsences);
        tabBtnEmploi = findViewById(R.id.tabBtnEmploi);
        badgeSemester = findViewById(R.id.badgeNotesSemester);
        textAbsencesSubtitle = findViewById(R.id.textAbsencesSubtitle);

        RecyclerView notesRecycler = findViewById(R.id.recyclerNotes);
        notesRecycler.setLayoutManager(new LinearLayoutManager(this));
        moduleAdapter = new ModuleAdapter();
        notesRecycler.setAdapter(moduleAdapter);

        RecyclerView absRecycler = findViewById(R.id.recyclerAbsences);
        absRecycler.setLayoutManager(new GridLayoutManager(this, 2));
        absenceTileAdapter = new AbsenceTileAdapter();
        absRecycler.setAdapter(absenceTileAdapter);

        recyclerSchedule.setLayoutManager(new LinearLayoutManager(this));
        scheduleDayAdapter = new ScheduleDayAdapter(LayoutInflater.from(this));
        recyclerSchedule.setAdapter(scheduleDayAdapter);

        tabBtnNotes.setOnClickListener(v -> selectTab(0));
        tabBtnAbsences.setOnClickListener(v -> selectTab(1));
        tabBtnEmploi.setOnClickListener(v -> selectTab(2));
        findViewById(R.id.buttonReclamation).setOnClickListener(v -> openReclamationForm());

        wireMainNav(BottomNavHelper.Tab.NOTES);
        selectTab(0);
        loadNotesData();
        loadAbsencesData();
        loadScheduleData();
    }

    private void selectTab(int index) {
        int selectedText = ContextCompat.getColor(this, R.color.ai2);
        int idleText = ContextCompat.getColor(this, R.color.t2);
        tabBtnNotes.setBackgroundResource(
                index == 0 ? R.drawable.bg_notes_tab_selected : R.drawable.bg_notes_tab_idle);
        tabBtnNotes.setTextColor(index == 0 ? selectedText : idleText);
        tabBtnAbsences.setBackgroundResource(
                index == 1 ? R.drawable.bg_notes_tab_selected : R.drawable.bg_notes_tab_idle);
        tabBtnAbsences.setTextColor(index == 1 ? selectedText : idleText);
        tabBtnEmploi.setBackgroundResource(
                index == 2 ? R.drawable.bg_notes_tab_selected : R.drawable.bg_notes_tab_idle);
        tabBtnEmploi.setTextColor(index == 2 ? selectedText : idleText);

        panelNotes.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        panelAbsences.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        recyclerSchedule.setVisibility(index == 2 ? View.VISIBLE : View.GONE);
    }

    private void loadNotesData() {
        studentRepository.fetchNotes().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(NotesController.this, "Erreur chargement notes", Toast.LENGTH_SHORT).show();
                    return;
                }
                Map<String, Object> body = response.body();
                Object sem = body.get("semester");
                if (sem != null) {
                    semesterLabel = String.valueOf(sem);
                    badgeSemester.setText(semesterLabel);
                }
                Object moyenne = body.get("moyenneGenerale");
                if (moyenne != null) {
                    ((TextView) findViewById(R.id.textNotesAverage)).setText(moyenne + "/20");
                }
                Object mention = body.get("mention");
                if (mention != null) {
                    ((TextView) findViewById(R.id.pillMention)).setText("Mention: " + mention);
                }
                Object rang = body.get("rang");
                if (rang != null) {
                    ((TextView) findViewById(R.id.pillRank)).setText("Rang: " + rang);
                }
                Object credits = body.get("credits");
                if (credits != null) {
                    ((TextView) findViewById(R.id.pillCredits)).setText("Credits: " + credits);
                }
                bindModules(body);
                textAbsencesSubtitle.setText(getString(R.string.absences_subtitle_demo, semesterLabel));
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(NotesController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAbsencesData() {
        studentRepository.fetchAbsences().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }
                Map<String, Object> body = response.body();
                Object sem = body.get("semester");
                if (sem != null) {
                    semesterLabel = String.valueOf(sem);
                    badgeSemester.setText(semesterLabel);
                    textAbsencesSubtitle.setText(getString(R.string.absences_subtitle_demo, semesterLabel));
                }
                List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
                absenceTileAdapter.submitList(items != null ? items : new ArrayList<>());
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                // optional toast
            }
        });
    }

    private void loadScheduleData() {
        studentRepository.fetchSchedule().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    scheduleDayAdapter.submitDays(new ArrayList<>());
                    return;
                }
                List<Map<String, Object>> days = (List<Map<String, Object>>) response.body().get("days");
                scheduleDayAdapter.submitDays(days != null ? days : new ArrayList<>());
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                scheduleDayAdapter.submitDays(new ArrayList<>());
            }
        });
    }

    private void bindModules(Map<String, Object> body) {
        List<Map<String, Object>> raw = (List<Map<String, Object>>) body.get("modules");
        this.modulesRaw.clear();
        if (raw == null) {
            moduleAdapter.submitList(new ArrayList<>());
            return;
        }
        this.modulesRaw.addAll(raw);
        List<Module> modules = new ArrayList<>();
        for (Map<String, Object> item : raw) {
            modules.add(ModuleParser.fromMap(item));
        }
        moduleAdapter.submitList(modules);
    }

    private void openReclamationForm() {
        if (modulesRaw.isEmpty()) {
            Toast.makeText(this, "Chargez d'abord vos notes", Toast.LENGTH_SHORT).show();
            return;
        }
        View content = getLayoutInflater().inflate(R.layout.dialog_reclamation_form, null, false);
        Spinner spinner = content.findViewById(R.id.spinnerReclamationModule);
        EditText message = content.findViewById(R.id.editReclamationMessage);

        ArrayList<String> labels = new ArrayList<>();
        for (Map<String, Object> m : modulesRaw) {
            labels.add(str(m.get("name")) + " (" + str(m.get("id")) + ")");
        }
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels);
        spinner.setAdapter(adapter);

        new AlertDialog.Builder(this)
                .setView(content)
                .setNegativeButton(R.string.ai_dialog_close, (d, w) -> d.dismiss())
                .setPositiveButton(
                        R.string.dialog_reclamation_send,
                        (d, w) -> {
                            String msg = message.getText().toString().trim();
                            if (msg.isEmpty()) {
                                Toast.makeText(this, "Decrivez votre reclamation", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            int pos = spinner.getSelectedItemPosition();
                            if (pos < 0 || pos >= modulesRaw.size()) {
                                return;
                            }
                            Map<String, Object> mod = modulesRaw.get(pos);
                            submitReclamation(str(mod.get("id")), str(mod.get("name")), msg);
                        })
                .show();
    }

    private void submitReclamation(String moduleId, String moduleName, String text) {
        studentRepository
                .postReclamation(moduleId, moduleName, text)
                .enqueue(
                        new Callback<Map<String, Object>>() {
                            @Override
                            public void onResponse(
                                    Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                if (handleUnauthorizedResponse(response.code())) {
                                    return;
                                }
                                if (response.isSuccessful() && response.body() != null) {
                                    Object serverMsg = response.body().get("message");
                                    Toast.makeText(
                                                    NotesController.this,
                                                    serverMsg != null
                                                            ? String.valueOf(serverMsg)
                                                            : getString(R.string.toast_reclamation_sent),
                                                    Toast.LENGTH_LONG)
                                            .show();
                                } else {
                                    Toast.makeText(
                                                    NotesController.this,
                                                    "Erreur envoi reclamation",
                                                    Toast.LENGTH_SHORT)
                                            .show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                Toast.makeText(NotesController.this, "Reseau indisponible", Toast.LENGTH_SHORT)
                                        .show();
                            }
                        });
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
