package com.nexstudy.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.AppNotification;

import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.Holder> {

    public interface OnNotificationClickListener {
        void onOpen(AppNotification notification);
    }

    private final List<AppNotification> items = new ArrayList<>();
    private OnNotificationClickListener listener;

    public void setListener(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<AppNotification> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        AppNotification n = items.get(position);
        holder.icon.setText(emoji(n.getIconType()));
        holder.title.setText(n.getTitle());
        holder.preview.setText(n.getPreview());
        holder.time.setText(n.getTimeLabel());
        holder.unreadDot.setVisibility(n.isRead() ? View.GONE : View.VISIBLE);
        holder.itemView.setAlpha(n.isRead() ? 0.75f : 1f);
        holder.itemView.setOnClickListener(
                v -> {
                    if (listener != null) {
                        listener.onOpen(n);
                    }
                });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private static String emoji(String type) {
        if (type == null) {
            return "🔔";
        }
        switch (type) {
            case "note":
                return "📝";
            case "ai":
                return "🤖";
            case "admin":
                return "🏫";
            case "schedule":
                return "📅";
            case "message":
                return "✉️";
            default:
                return "🔔";
        }
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView title;
        final TextView preview;
        final TextView time;
        final View unreadDot;

        Holder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.textNotifIcon);
            title = itemView.findViewById(R.id.textNotifTitle);
            preview = itemView.findViewById(R.id.textNotifPreview);
            time = itemView.findViewById(R.id.textNotifTime);
            unreadDot = itemView.findViewById(R.id.dotUnread);
        }
    }
}
