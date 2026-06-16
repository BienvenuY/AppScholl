package com.nexstudy.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.Message;
import com.nexstudy.model.repository.StudentRepository;
import com.nexstudy.view.BottomNavHelper;
import com.nexstudy.view.adapters.MessageThreadAdapter;
import com.nexstudy.view.adapters.SuggestionAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressWarnings("unchecked")
public class MessageController extends BaseAuthenticatedController {

    private MessageThreadAdapter messageThreadAdapter;
    private SuggestionAdapter suggestionAdapter;
    private StudentRepository studentRepository;
    private TextView inboxHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        studentRepository = new StudentRepository();
        RecyclerView threadsRecycler = findViewById(R.id.recyclerThreads);
        threadsRecycler.setLayoutManager(new LinearLayoutManager(this));
        messageThreadAdapter = new MessageThreadAdapter();
        messageThreadAdapter.setListener(this::openMessageDetail);
        threadsRecycler.setAdapter(messageThreadAdapter);

        RecyclerView suggRecycler = findViewById(R.id.recyclerSuggestions);
        suggestionAdapter = new SuggestionAdapter();
        suggRecycler.setAdapter(suggestionAdapter);

        inboxHeader = findViewById(R.id.textInboxHeader);

        EditText search = findViewById(R.id.editSearchMessages);
        search.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        messageThreadAdapter.filterByQuery(s != null ? s.toString() : "");
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });

        findViewById(R.id.buttonCompose).setOnClickListener(v -> Toast.makeText(this, R.string.toast_compose_wip, Toast.LENGTH_SHORT).show());
        findViewById(R.id.buttonSuggestionCreate).setOnClickListener(v -> openSuggestionForm());

        wireMainNav(BottomNavHelper.Tab.MESSAGES);
        loadMessages();
    }

    private void openSuggestionForm() {
        View content = getLayoutInflater().inflate(R.layout.dialog_suggestion_form, null, false);
        EditText title = content.findViewById(R.id.editSuggestionTitle);
        EditText message = content.findViewById(R.id.editSuggestionMessage);
        new AlertDialog.Builder(this)
                .setView(content)
                .setNegativeButton(R.string.ai_dialog_close, (d, w) -> d.dismiss())
                .setPositiveButton(
                        R.string.dialog_suggestion_send,
                        (d, w) -> {
                            String t = title.getText().toString().trim();
                            String m = message.getText().toString().trim();
                            if (t.isEmpty()) {
                                Toast.makeText(this, "Indiquez un titre", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            submitSuggestion(t, m);
                        })
                .show();
    }

    private void submitSuggestion(String title, String message) {
        studentRepository.postSuggestion(title, message).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (response.isSuccessful()) {
                    Toast.makeText(MessageController.this, R.string.toast_suggestion_sent, Toast.LENGTH_SHORT)
                            .show();
                    loadMessages();
                } else {
                    Toast.makeText(MessageController.this, "Erreur envoi suggestion", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(MessageController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openMessageDetail(Message msg) {
        Intent i = new Intent(this, MessageDetailController.class);
        i.putExtra(MessageDetailController.EXTRA_THREAD, msg.getSender());
        i.putExtra(MessageDetailController.EXTRA_SUBJECT, msg.getSubject());
        i.putExtra(MessageDetailController.EXTRA_TIME, msg.getTimeLabel());
        i.putExtra(MessageDetailController.EXTRA_BODY, msg.getBody());
        startActivity(i);
    }

    private void loadMessages() {
        studentRepository.fetchMessages().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (handleUnauthorizedResponse(response.code())) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(MessageController.this, "Erreur chargement messages", Toast.LENGTH_SHORT).show();
                    return;
                }
                bindThreads(response.body());
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(MessageController.this, "Reseau indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindThreads(Map<String, Object> body) {
        List<Map<String, Object>> rawThreads = (List<Map<String, Object>>) body.get("threads");
        if (rawThreads == null) {
            rawThreads = new ArrayList<>();
        }
        List<Message> messages = new ArrayList<>();
        for (Map<String, Object> item : rawThreads) {
            int unread =
                    item.get("unreadCount") instanceof Number
                            ? ((Number) item.get("unreadCount")).intValue()
                            : (int) Double.parseDouble(String.valueOf(item.getOrDefault("unreadCount", 0)));
            Object ab = item.get("alertBadge");
            boolean alert = Boolean.TRUE.equals(ab);
            messages.add(
                    new Message(
                            String.valueOf(item.get("id")),
                            String.valueOf(item.get("thread")),
                            String.valueOf(item.get("subject")),
                            String.valueOf(item.get("preview")),
                            String.valueOf(item.getOrDefault("body", "")),
                            String.valueOf(item.getOrDefault("timeLabel", "")),
                            String.valueOf(item.getOrDefault("iconType", "")),
                            "open",
                            unread,
                            alert));
        }
        messageThreadAdapter.submitList(messages);

        List<Map<String, Object>> sug = (List<Map<String, Object>>) body.get("suggestions");
        suggestionAdapter.submitList(sug != null ? sug : new ArrayList<>());

        EditText edit = findViewById(R.id.editSearchMessages);
        messageThreadAdapter.filterByQuery(edit.getText() != null ? edit.getText().toString() : "");

        int unreadTotal = messageThreadAdapter.unreadTotal();
        inboxHeader.setText(
                unreadTotal > 0
                        ? getString(R.string.messages_inbox_header_fmt, unreadTotal)
                        : getString(R.string.messages_inbox_header_default));
    }
}
