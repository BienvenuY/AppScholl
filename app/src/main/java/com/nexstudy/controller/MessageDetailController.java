package com.nexstudy.controller;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.nexstudy.R;

public class MessageDetailController extends AppCompatActivity {

    public static final String EXTRA_THREAD = "extra_thread";
    public static final String EXTRA_SUBJECT = "extra_subject";
    public static final String EXTRA_TIME = "extra_time";
    public static final String EXTRA_BODY = "extra_body";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message_detail);

        String thread = getIntent().getStringExtra(EXTRA_THREAD);
        String subject = getIntent().getStringExtra(EXTRA_SUBJECT);
        String time = getIntent().getStringExtra(EXTRA_TIME);
        String body = getIntent().getStringExtra(EXTRA_BODY);

        TextView title = findViewById(R.id.textDetailTitle);
        title.setText(thread != null ? thread : "");

        TextView meta = findViewById(R.id.textDetailMeta);
        meta.setText(time != null ? time : "");

        TextView subj = findViewById(R.id.textDetailSubject);
        subj.setText(subject != null ? subject : "");

        TextView bodyTv = findViewById(R.id.textDetailBody);
        bodyTv.setText(body != null ? body : "");

        findViewById(R.id.buttonBackMessage).setOnClickListener(v -> finish());
    }
}
