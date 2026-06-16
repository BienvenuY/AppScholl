package com.nexstudy.view;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.nexstudy.R;

public final class BottomNavHelper {
    public enum Tab {
        HOME,
        AI,
        NOTES,
        MESSAGES,
        PROFILE
    }

    private BottomNavHelper() {
    }

    public static void bind(Activity activity, Tab active) {
        int accent = ContextCompat.getColor(activity, R.color.ai2);
        int muted = ContextCompat.getColor(activity, R.color.t3);

        setTab(activity, R.id.navHomeIcon, R.id.navHomeLabel, R.id.dotHome, active == Tab.HOME, accent, muted);
        setTab(activity, R.id.navAiIcon, R.id.navAiLabel, R.id.dotAi, active == Tab.AI, accent, muted);
        setTab(activity, R.id.navNotesIcon, R.id.navNotesLabel, R.id.dotNotes, active == Tab.NOTES, accent, muted);
        setTab(activity, R.id.navMessagesIcon, R.id.navMessagesLabel, R.id.dotMessages, active == Tab.MESSAGES, accent, muted);
        setTab(activity, R.id.navProfileIcon, R.id.navProfileLabel, R.id.dotProfile, active == Tab.PROFILE, accent, muted);
    }

    private static void setTab(Activity activity, int iconId, int labelId, int dotId, boolean active, int accent, int muted) {
        TextView icon = activity.findViewById(iconId);
        if (icon != null) {
            icon.setTextColor(active ? accent : muted);
        }
        TextView label = activity.findViewById(labelId);
        if (label != null) {
            label.setTextColor(active ? accent : muted);
        }
        View dot = activity.findViewById(dotId);
        if (dot != null) {
            dot.setVisibility(active ? View.VISIBLE : View.INVISIBLE);
        }
    }
}
