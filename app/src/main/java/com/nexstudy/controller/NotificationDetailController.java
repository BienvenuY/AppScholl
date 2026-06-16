package com.nexstudy.controller;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.nexstudy.R;

public class NotificationDetailController extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_notif_title";
    public static final String EXTRA_TIME = "extra_notif_time";
    public static final String EXTRA_PREVIEW = "extra_notif_preview";
    public static final String EXTRA_BODY = "extra_notif_body";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message_detail);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String time = getIntent().getStringExtra(EXTRA_TIME);
        String preview = getIntent().getStringExtra(EXTRA_PREVIEW);
        String body = getIntent().getStringExtra(EXTRA_BODY);

        ((TextView) findViewById(R.id.textDetailTitle)).setText(title != null ? title : "");
        ((TextView) findViewById(R.id.textDetailMeta)).setText(time != null ? time : "");
        ((TextView) findViewById(R.id.textDetailSubject)).setText(preview != null ? preview : "");
        ((TextView) findViewById(R.id.textDetailBody)).setText(body != null ? body : "");

        findViewById(R.id.buttonBackMessage).setOnClickListener(v -> finish());
    }
}
