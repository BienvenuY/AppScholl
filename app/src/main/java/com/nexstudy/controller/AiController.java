package com.nexstudy.controller;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.repository.StudentRepository;
import com.nexstudy.view.BottomNavHelper;
import com.nexstudy.view.adapters.StageProposalAdapter;
import com.nexstudy.view.adapters.UniversityProposalAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiController extends BaseAuthenticatedController {

    private View aiHeroCard;
    private View aiModelCard;
    private View aiChartCard;
    private View aiRisksCard;
    private TextView aiPlaceholder;
    private TextView aiHeroKicker;
    private TextView aiHeroPercent;
    private TextView aiHeroBadge;
    private TextView aiHeroInsight;
    private LinearLayout aiTagRow;
    private TextView aiHomeBaseline;
    private TextView aiHomeNlp;
    private View aiAlertCard;
    private TextView aiAlertTitle;
    private TextView aiAlertMeta;
    private TextView aiAlertMessage;
    private TextView aiChartTitle;
    private LinearLayout aiChartRow;
    private LinearLayout aiRisksContainer;
    private View aiStageCard;
    private TextView aiStageTitle;
    private TextView aiStageStatus;
    private TextView aiStageSubtitle;
    private ProgressBar aiStageProgress;
    private TextView aiStageHint;
    private LinearLayout aiStageTagsRow;
    private TextView aiStageOpenListHint;
    private View aiUniversityCard;
    private TextView aiUnivTitle;
    private TextView aiUnivStatus;
    private TextView aiUnivSubtitle;
    private ProgressBar aiUnivProgress;
    private TextView aiUnivHint;
    private LinearLayout aiUnivTagsRow;
    private TextView aiUniversityOpenListHint;
    private TextView aiActionsSectionTitle;
    private LinearLayout aiActionsContainer;
    private TextView aiFooterMeta;

    private StudentRepository studentRepository;
    private LayoutInflater inflater;
    private float density;
    private final ArrayList<Map<String, Object>> stageProposals = new ArrayList<>();
    private final ArrayList<Map<String, Object>> universityProposals = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai);
        studentRepository = new StudentRepository();
        inflater = LayoutInflater.from(this);
        density = getResources().getDisplayMetrics().density;

        aiPlaceholder = findViewById(R.id.aiPlaceholder);
        aiHeroCard = findViewById(R.id.aiHeroCard);
        aiHeroKicker = findViewById(R.id.aiHeroKicker);
        aiHeroPercent = findViewById(R.id.aiHeroPercent);
        aiHeroBadge = findViewById(R.id.aiHeroBadge);
        aiHeroInsight = findViewById(R.id.aiHeroInsight);
        aiTagRow = findViewById(R.id.aiTagRow);
        aiModelCard = findViewById(R.id.aiModelCard);
        aiHomeBaseline = findViewById(R.id.aiHomeBaseline);
        aiHomeNlp = findViewById(R.id.aiHomeNlp);
        aiAlertCard = findViewById(R.id.aiAlertCard);
        aiAlertTitle = findViewById(R.id.aiAlertTitle);
        aiAlertMeta = findViewById(R.id.aiAlertMeta);
        aiAlertMessage = findViewById(R.id.aiAlertMessage);
        aiChartCard = findViewById(R.id.aiChartCard);
        aiChartTitle = findViewById(R.id.aiChartTitle);
        aiChartRow = findViewById(R.id.aiChartRow);
        aiRisksCard = findViewById(R.id.aiRisksCard);
        aiRisksContainer = findViewById(R.id.aiRisksContainer);
        aiStageCard = findViewById(R.id.aiStageCard);
        aiStageTitle = findViewById(R.id.aiStageTitle);
        aiStageStatus = findViewById(R.id.aiStageStatus);
        aiStageSubtitle = findViewById(R.id.aiStageSubtitle);
        aiStageProgress = findViewById(R.id.aiStageProgress);
        aiStageHint = findViewById(R.id.aiStageHint);
        aiStageTagsRow = findViewById(R.id.aiStageTagsRow);
        aiStageOpenListHint = findViewById(R.id.aiStageOpenListHint);
        aiUniversityCard = findViewById(R.id.aiUniversityCard);
        aiUnivTitle = findViewById(R.id.aiUnivTitle);
        aiUnivStatus = findViewById(R.id.aiUnivStatus);
        aiUnivSubtitle = findViewById(R.id.aiUnivSubtitle);
        aiUnivProgress = findViewById(R.id.aiUnivProgress);
        aiUnivHint = findViewById(R.id.aiUnivHint);
        aiUnivTagsRow = findViewById(R.id.aiUnivTagsRow);
        aiUniversityOpenListHint = findViewById(R.id.aiUniversityOpenListHint);
        aiActionsSectionTitle = findViewById(R.id.aiActionsSectionTitle);
        aiActionsContainer = findViewById(R.id.aiActionsContainer);
        aiFooterMeta = findViewById(R.id.aiFooterMeta);

        wireMainNav(BottomNavHelper.Tab.AI);
        findViewById(R.id.buttonAiRefresh).setOnClickListener(v -> loadAiPage());
        aiStageCard.setOnClickListener(v -> openStageProposalsDialog());
        aiUniversityCard.setOnClickListener(v -> openUniversityProposalsDialog());

        loadAiPage();
    }

    private void openUniversityProposalsDialog() {
        if (universityProposals.isEmpty()) {
            Toast.makeText(this, R.string.ai_university_no_proposals, Toast.LENGTH_SHORT).show();
            return;
        }
        View content = inflater.inflate(R.layout.dialog_university_proposals, null, false);
        RecyclerView rv = content.findViewById(R.id.recyclerUniversityProposals);
        rv.setLayoutManager(new LinearLayoutManager(this));
        UniversityProposalAdapter adapter = new UniversityProposalAdapter();
        adapter.submitList(new ArrayList<>(universityProposals));
        rv.setAdapter(adapter);
        new AlertDialog.Builder(this)
                .setView(content)
                .setPositiveButton(R.string.ai_dialog_close, (d, w) -> d.dismiss())
                .show();
    }

    private void handleActionClick(String actionId) {
        if ("simulate_avg".equals(actionId)) {
            openSimulateAverageDialog();
        } else if ("stage_dossier".equals(actionId)) {
            openStageChecklistDialog();
        } else if ("review_algo".equals(actionId)) {
            Toast.makeText(this, R.string.action_review_algo_toast, Toast.LENGTH_LONG).show();
        }
    }

    private void openSimulateAverageDialog() {
        studentRepository.fetchNotes().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(AiController.this, "Impossible de charger les notes", Toast.LENGTH_SHORT).show();
                    return;
                }
                showSimulateDialog(response.body());
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AiController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void showSimulateDialog(Map<String, Object> notesBody) {
        List<Map<String, Object>> modules = (List<Map<String, Object>>) notesBody.get("modules");
        if (modules == null || modules.isEmpty()) {
            Toast.makeText(this, "Aucun module disponible", Toast.LENGTH_SHORT).show();
            return;
        }
        View content = inflater.inflate(R.layout.dialog_simulate_average, null, false);
        LinearLayout container = content.findViewById(R.id.containerSimulateGrades);
        TextView result = content.findViewById(R.id.textSimulateResult);
        ArrayList<EditText> gradeInputs = new ArrayList<>();

        for (Map<String, Object> mod : modules) {
            View row = inflater.inflate(R.layout.item_simulate_grade_row, container, false);
            TextView name = row.findViewById(R.id.textSimModuleName);
            EditText grade = row.findViewById(R.id.editSimGrade);
            name.setText(str(mod.get("name")));
            grade.setText(String.valueOf(num(mod.get("grade"))));
            row.setTag(R.id.tag_module_id, str(mod.get("id")));
            gradeInputs.add(grade);
            container.addView(row);
        }

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setView(content)
                        .setNegativeButton(R.string.ai_dialog_close, (d, w) -> d.dismiss())
                        .setPositiveButton(R.string.dialog_simulate_run, null)
                        .create();
        dialog.setOnShowListener(
                d -> {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setOnClickListener(
                                    v -> {
                                        Map<String, Object> grades = new HashMap<>();
                                        for (int i = 0; i < modules.size(); i++) {
                                            String mid = str(modules.get(i).get("id"));
                                            String raw = gradeInputs.get(i).getText().toString().trim();
                                            if (!raw.isEmpty()) {
                                                try {
                                                    grades.put(mid, Double.parseDouble(raw.replace(',', '.')));
                                                } catch (NumberFormatException ignored) {
                                                    Toast.makeText(
                                                                    AiController.this,
                                                                    "Note invalide pour "
                                                                            + modules.get(i).get("name"),
                                                                    Toast.LENGTH_SHORT)
                                                            .show();
                                                    return;
                                                }
                                            }
                                        }
                                        runSimulation(grades, result);
                                    });
                });
        dialog.show();
    }

    private void runSimulation(Map<String, Object> grades, TextView resultView) {
        studentRepository
                .simulateAverage(grades)
                .enqueue(
                        new Callback<Map<String, Object>>() {
                            @Override
                            public void onResponse(
                                    Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                if (!response.isSuccessful() || response.body() == null) {
                                    Toast.makeText(AiController.this, "Erreur simulation", Toast.LENGTH_SHORT)
                                            .show();
                                    return;
                                }
                                Map<String, Object> body = response.body();
                                resultView.setVisibility(View.VISIBLE);
                                resultView.setText(
                                        getString(
                                                R.string.dialog_simulate_result_fmt,
                                                String.valueOf(body.get("moyenneSimulee")),
                                                str(body.get("mention")),
                                                str(body.get("successPercent")),
                                                str(body.get("insight"))));
                            }

                            @Override
                            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                Toast.makeText(AiController.this, "Reseau indisponible", Toast.LENGTH_SHORT)
                                        .show();
                            }
                        });
    }

    private void openStageChecklistDialog() {
        studentRepository.fetchStageChecklist().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(AiController.this, "Erreur chargement checklist", Toast.LENGTH_SHORT).show();
                    return;
                }
                showStageChecklistDialog(response.body());
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AiController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void showStageChecklistDialog(Map<String, Object> body) {
        View content = inflater.inflate(R.layout.dialog_stage_checklist, null, false);
        TextView progress = content.findViewById(R.id.textStageProgress);
        LinearLayout checklist = content.findViewById(R.id.containerStageChecklist);
        TextView absences = content.findViewById(R.id.textStageAbsences);

        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        List<Map<String, Object>> absList = (List<Map<String, Object>>) body.get("absencesSummary");
        ArrayList<CheckBox> boxes = new ArrayList<>();

        int pct = (int) num(body.get("progressPercent"));
        progress.setText(
                getString(
                        R.string.dialog_stage_progress_fmt,
                        pct,
                        countDone(items),
                        items != null ? items.size() : 0));

        StringBuilder absText = new StringBuilder();
        if (absList != null) {
            for (Map<String, Object> a : absList) {
                absText.append("• ")
                        .append(str(a.get("module")))
                        .append(" : ")
                        .append(str(a.get("usedHours")))
                        .append("h / ")
                        .append(str(a.get("maxHours")))
                        .append("h\n");
            }
        }
        absences.setText(absText.toString().trim());

        if (items != null) {
            for (Map<String, Object> item : items) {
                CheckBox cb = new CheckBox(this);
                cb.setText(str(item.get("label")));
                cb.setTextColor(getColor(R.color.t1));
                cb.setChecked(bool(item.get("done")));
                cb.setTag(str(item.get("id")));
                boxes.add(cb);
                checklist.addView(cb);
            }
        }

        new AlertDialog.Builder(this)
                .setView(content)
                .setNegativeButton(R.string.ai_dialog_close, (d, w) -> d.dismiss())
                .setPositiveButton(
                        R.string.dialog_stage_save,
                        (d, w) -> {
                            ArrayList<String> checked = new ArrayList<>();
                            for (CheckBox cb : boxes) {
                                if (cb.isChecked()) {
                                    checked.add(String.valueOf(cb.getTag()));
                                }
                            }
                            studentRepository
                                    .updateStageChecklist(checked)
                                    .enqueue(
                                            new Callback<Map<String, Object>>() {
                                                @Override
                                                public void onResponse(
                                                        Call<Map<String, Object>> call,
                                                        Response<Map<String, Object>> response) {
                                                    if (response.isSuccessful() && response.body() != null) {
                                                        int p =
                                                                (int)
                                                                        num(
                                                                                response.body()
                                                                                        .get(
                                                                                                "progressPercent"));
                                                        Toast.makeText(
                                                                        AiController.this,
                                                                        getString(
                                                                                R.string
                                                                                        .dialog_stage_progress_fmt,
                                                                                p,
                                                                                checked.size(),
                                                                                boxes.size()),
                                                                        Toast.LENGTH_LONG)
                                                                .show();
                                                    }
                                                }

                                                @Override
                                                public void onFailure(
                                                        Call<Map<String, Object>> call, Throwable t) {
                                                    Toast.makeText(
                                                                    AiController.this,
                                                                    "Enregistrement local effectue",
                                                                    Toast.LENGTH_SHORT)
                                                            .show();
                                                }
                                            });
                        })
                .show();
    }

    private static int countDone(List<Map<String, Object>> items) {
        if (items == null) {
            return 0;
        }
        int n = 0;
        for (Map<String, Object> i : items) {
            if (bool(i.get("done"))) {
                n++;
            }
        }
        return n;
    }

    private void openStageProposalsDialog() {
        if (stageProposals.isEmpty()) {
            Toast.makeText(this, R.string.ai_stage_no_proposals, Toast.LENGTH_SHORT).show();
            return;
        }
        View content = inflater.inflate(R.layout.dialog_stage_proposals, null, false);
        RecyclerView rv = content.findViewById(R.id.recyclerStageProposals);
        rv.setLayoutManager(new LinearLayoutManager(this));
        StageProposalAdapter adapter = new StageProposalAdapter();
        adapter.submitList(new ArrayList<>(stageProposals));
        rv.setAdapter(adapter);
        new AlertDialog.Builder(this)
                .setView(content)
                .setPositiveButton(R.string.ai_dialog_close, (d, w) -> d.dismiss())
                .show();
    }

    private void loadAiPage() {
        studentRepository.fetchAiPrediction().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    bindAi(response.body());
                } else {
                    Toast.makeText(AiController.this, "Erreur chargement IA", Toast.LENGTH_SHORT).show();
                    bindAi(null);
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(AiController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
                bindAi(null);
            }
        });
    }

    private void bindAi(Map<String, Object> root) {
        runOnUiThread(() -> {
            if (!isScreenDataValid(root)) {
                showOfflineState();
                return;
            }
            aiPlaceholder.setVisibility(View.GONE);
            aiHeroCard.setVisibility(View.VISIBLE);
            aiChartCard.setVisibility(View.VISIBLE);
            aiRisksCard.setVisibility(View.VISIBLE);

            String semester = str(root.get("semester"));
            aiHeroKicker.setText(getString(R.string.ai_hero_kicker_fmt, semester));
            aiHeroPercent.setText(fmtPercentInt(root.get("globalSuccessPercent")) + "%");
            aiHeroBadge.setText("✓ " + str(root.get("badge")));
            aiHeroInsight.setText(str(root.get("insight")));

            aiTagRow.removeAllViews();
            fillTags(aiTagRow, root.get("tags"));

            Map<String, Object> home = asMap(root.get("home"));
            if (home != null) {
                aiModelCard.setVisibility(View.VISIBLE);
                aiHomeBaseline.setText(str(home.get("baseline")));
                boolean nlp = bool(home.get("nlpActive"));
                aiHomeNlp.setText(nlp ? getString(R.string.ai_nlp_active) : getString(R.string.ai_nlp_inactive));
            } else {
                aiModelCard.setVisibility(View.GONE);
            }

            Map<String, Object> alert = asMap(root.get("alert"));
            if (alert != null && bool(alert.get("visible"))) {
                aiAlertCard.setVisibility(View.VISIBLE);
                aiAlertTitle.setText(str(alert.get("title")));
                aiAlertMeta.setText(
                        getString(
                                R.string.ai_alert_meta_fmt,
                                str(alert.get("currentGrade")),
                                str(alert.get("riskPercent"))));
                aiAlertMessage.setText(str(alert.get("message")));
            } else {
                aiAlertCard.setVisibility(View.GONE);
            }

            Map<String, Object> chart = asMap(root.get("chart"));
            fillChart(chart);

            aiRisksContainer.removeAllViews();
            fillRisks(root.get("risks"));

            Map<String, Object> stage = asMap(root.get("stage"));
            if (stage != null) {
                aiStageCard.setVisibility(View.VISIBLE);
                assignStageProposals(stage.get("proposals"));
                aiStageTitle.setText(str(stage.get("title")));
                aiStageStatus.setText(str(stage.get("status")));
                aiStageSubtitle.setText(str(stage.get("subtitle")));
                int sp = (int) num(stage.get("progressPercent"));
                aiStageProgress.setProgress(Math.max(0, Math.min(100, sp)));
                aiStageHint.setText(str(stage.get("hint")));
                aiStageTagsRow.removeAllViews();
                fillStringTags(aiStageTagsRow, stage.get("tags"));
                aiStageOpenListHint.setVisibility(stageProposals.isEmpty() ? View.GONE : View.VISIBLE);
            } else {
                stageProposals.clear();
                aiStageCard.setVisibility(View.GONE);
            }

            Map<String, Object> university = asMap(root.get("university"));
            if (university != null) {
                aiUniversityCard.setVisibility(View.VISIBLE);
                assignUniversityProposals(university.get("proposals"));
                aiUnivTitle.setText(str(university.get("title")));
                aiUnivStatus.setText(str(university.get("status")));
                aiUnivSubtitle.setText(str(university.get("subtitle")));
                int up = (int) num(university.get("progressPercent"));
                aiUnivProgress.setProgress(Math.max(0, Math.min(100, up)));
                aiUnivProgress.setProgressTintList(ColorStateList.valueOf(getColor(R.color.ice)));
                aiUnivHint.setText(str(university.get("hint")));
                aiUnivTagsRow.removeAllViews();
                fillStringTagsStyled(
                        aiUnivTagsRow,
                        university.get("tags"),
                        R.drawable.bg_tag_ice,
                        R.color.ice);
                aiUniversityOpenListHint.setVisibility(universityProposals.isEmpty() ? View.GONE : View.VISIBLE);
            } else {
                universityProposals.clear();
                aiUniversityCard.setVisibility(View.GONE);
            }

            Object actionsObj = root.get("actions");
            if (actionsObj instanceof List && !((List<?>) actionsObj).isEmpty()) {
                aiActionsSectionTitle.setVisibility(View.VISIBLE);
                aiActionsContainer.setVisibility(View.VISIBLE);
                aiActionsContainer.removeAllViews();
                for (Object o : (List<?>) actionsObj) {
                    Map<String, Object> a = asMap(o);
                    if (a == null) {
                        continue;
                    }
                    View row = inflater.inflate(R.layout.item_ai_action_row, aiActionsContainer, false);
                    ((TextView) row.findViewById(R.id.textActionTitle)).setText(str(a.get("title")));
                    ((TextView) row.findViewById(R.id.textActionSubtitle)).setText(str(a.get("subtitle")));
                    String actionId = str(a.get("id"));
                    row.setClickable(true);
                    row.setFocusable(true);
                    row.setOnClickListener(v -> handleActionClick(actionId));
                    aiActionsContainer.addView(row);
                }
            } else {
                aiActionsSectionTitle.setVisibility(View.GONE);
                aiActionsContainer.setVisibility(View.GONE);
            }

            aiFooterMeta.setText(
                    getString(
                            R.string.ai_footer_fmt,
                            str(root.get("modelFile")),
                            fmtPercentInt(root.get("confidencePercent"))));
        });
    }

    private void showOfflineState() {
        aiPlaceholder.setVisibility(View.VISIBLE);
        aiHeroCard.setVisibility(View.GONE);
        aiModelCard.setVisibility(View.GONE);
        aiAlertCard.setVisibility(View.GONE);
        aiChartCard.setVisibility(View.GONE);
        aiRisksCard.setVisibility(View.GONE);
        aiStageCard.setVisibility(View.GONE);
        stageProposals.clear();
        aiUniversityCard.setVisibility(View.GONE);
        universityProposals.clear();
        aiActionsSectionTitle.setVisibility(View.GONE);
        aiActionsContainer.setVisibility(View.GONE);
        aiFooterMeta.setText("");
    }

    private void assignStageProposals(Object proposalsObj) {
        stageProposals.clear();
        List<?> raw = listOrNull(proposalsObj);
        if (raw == null) {
            return;
        }
        for (Object o : raw) {
            Map<String, Object> m = asMap(o);
            if (m != null) {
                stageProposals.add(m);
            }
        }
    }

    private void assignUniversityProposals(Object proposalsObj) {
        universityProposals.clear();
        List<?> raw = listOrNull(proposalsObj);
        if (raw == null) {
            return;
        }
        for (Object o : raw) {
            Map<String, Object> m = asMap(o);
            if (m != null) {
                universityProposals.add(m);
            }
        }
    }

    private boolean isScreenDataValid(Map<String, Object> root) {
        if (root == null || root.isEmpty()) {
            return false;
        }
        return root.containsKey("globalSuccessPercent");
    }

    private void fillTags(LinearLayout row, Object tagsObj) {
        if (!(tagsObj instanceof List)) {
            return;
        }
        for (Object o : (List<?>) tagsObj) {
            Map<String, Object> t = asMap(o);
            if (t == null) {
                continue;
            }
            TextView chip = new TextView(this);
            chip.setText(str(t.get("label")));
            chip.setTextSize(11);
            String tone = str(t.get("tone"));
            chip.setTextColor(tagTextColor(tone));
            int padH = (int) (11 * density);
            int padV = (int) (5 * density);
            chip.setPadding(padH, padV, padH, padV);
            chip.setBackgroundResource(tagBackground(tone));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd((int) (8 * density));
            row.addView(chip, lp);
        }
    }

    private int tagBackground(String tone) {
        if ("mint".equals(tone)) {
            return R.drawable.bg_tag_mint;
        }
        if ("ice".equals(tone)) {
            return R.drawable.bg_tag_ice;
        }
        if ("purple".equals(tone)) {
            return R.drawable.bg_tag_purple;
        }
        return R.drawable.bg_pill;
    }

    private int tagTextColor(String tone) {
        if ("mint".equals(tone)) {
            return getColor(R.color.mint);
        }
        if ("ice".equals(tone)) {
            return getColor(R.color.ice);
        }
        if ("purple".equals(tone)) {
            return getColor(R.color.ai2);
        }
        return getColor(R.color.t3);
    }

    private void fillStringTags(LinearLayout row, Object tagsObj) {
        fillStringTagsStyled(row, tagsObj, R.drawable.bg_tag_purple, R.color.ai2);
    }

    private void fillStringTagsStyled(LinearLayout row, Object tagsObj, int backgroundRes, int textColorRes) {
        if (!(tagsObj instanceof List)) {
            return;
        }
        for (Object o : (List<?>) tagsObj) {
            TextView chip = new TextView(this);
            chip.setText(str(o));
            chip.setTextSize(11);
            chip.setTextColor(getColor(textColorRes));
            int padH = (int) (11 * density);
            int padV = (int) (5 * density);
            chip.setPadding(padH, padV, padH, padV);
            chip.setBackgroundResource(backgroundRes);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd((int) (8 * density));
            row.addView(chip, lp);
        }
    }

    private void fillChart(Map<String, Object> chart) {
        aiChartRow.removeAllViews();
        if (chart == null) {
            aiChartTitle.setText(getString(R.string.ai_section_evolution));
            return;
        }
        List<?> labels = listOrNull(chart.get("labels"));
        List<?> values = listOrNull(chart.get("values"));
        int n = labels == null ? 0 : labels.size();
        if (values != null && values.size() < n) {
            n = values.size();
        }
        aiChartTitle.setText(getString(R.string.ai_chart_title_fmt, n));

        if (labels == null || values == null || n == 0) {
            return;
        }

        double minV = Double.MAX_VALUE;
        double maxV = Double.MIN_VALUE;
        double[] v = new double[n];
        for (int i = 0; i < n; i++) {
            v[i] = num(values.get(i));
            minV = Math.min(minV, v[i]);
            maxV = Math.max(maxV, v[i]);
        }
        if (maxV <= minV) {
            maxV = minV + 1;
        }

        int slotPx = (int) (100 * density + 0.5f);
        int minBar = (int) (4 * density + 0.5f);

        for (int i = 0; i < n; i++) {
            View col = inflater.inflate(R.layout.item_ai_chart_column, aiChartRow, false);
            TextView lab = col.findViewById(R.id.chartLabel);
            lab.setText(str(labels.get(i)));
            View bar = col.findViewById(R.id.chartBar);
            double ratio = (v[i] - minV) / (maxV - minV);
            int h = minBar + (int) (ratio * (slotPx - minBar));
            View barSlot = col.findViewById(R.id.chartBarSlot);
            barSlot.getLayoutParams().height = slotPx;
            FrameLayoutParamsCompat(bar, h);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            aiChartRow.addView(col, lp);
        }
    }

    private void FrameLayoutParamsCompat(View bar, int heightPx) {
        ViewGroup.LayoutParams lp = bar.getLayoutParams();
        if (lp instanceof android.widget.FrameLayout.LayoutParams) {
            ((android.widget.FrameLayout.LayoutParams) lp).height = heightPx;
            ((android.widget.FrameLayout.LayoutParams) lp).gravity = android.view.Gravity.BOTTOM;
        } else {
            android.widget.FrameLayout.LayoutParams flp =
                    new android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightPx);
            flp.gravity = android.view.Gravity.BOTTOM;
            bar.setLayoutParams(flp);
            return;
        }
        bar.setLayoutParams(lp);
    }

    private void fillRisks(Object risksObj) {
        if (!(risksObj instanceof List) || ((List<?>) risksObj).isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(getString(R.string.ai_risks_empty));
            empty.setTextColor(getColor(R.color.t2));
            empty.setTextSize(13);
            aiRisksContainer.addView(empty);
            return;
        }
        for (Object o : (List<?>) risksObj) {
            Map<String, Object> r = asMap(o);
            if (r == null) {
                continue;
            }
            View row = inflater.inflate(R.layout.item_ai_risk_row, aiRisksContainer, false);
            TextView name = row.findViewById(R.id.textRiskModule);
            ProgressBar bar = row.findViewById(R.id.barRisk);
            TextView pct = row.findViewById(R.id.textRiskPct);
            int p = (int) Math.round(num(r.get("percent")));
            p = Math.max(0, Math.min(100, p));
            name.setText(str(r.get("module")));
            bar.setProgress(p);
            pct.setText(p + "%");
            tintProgress(bar, riskColor(p));
            aiRisksContainer.addView(row);
        }
    }

    private int riskColor(int p) {
        if (p >= 60) {
            return getColor(R.color.fire);
        }
        if (p >= 30) {
            return getColor(R.color.sun);
        }
        return getColor(R.color.mint);
    }

    private void tintProgress(ProgressBar bar, int color) {
        bar.setProgressTintList(ColorStateList.valueOf(color));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object o) {
        if (o instanceof Map) {
            return (Map<String, Object>) o;
        }
        return null;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static double num(Object o) {
        if (o instanceof Number) {
            return ((Number) o).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (Exception e) {
            return 0;
        }
    }

    private static boolean bool(Object o) {
        if (o instanceof Boolean) {
            return (Boolean) o;
        }
        return false;
    }

    private static List<?> listOrNull(Object o) {
        return o instanceof List ? (List<?>) o : null;
    }

    private static String fmtPercentInt(Object o) {
        return String.valueOf((int) Math.round(num(o)));
    }
}
