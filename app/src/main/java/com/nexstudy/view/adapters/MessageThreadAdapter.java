package com.nexstudy.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MessageThreadAdapter extends RecyclerView.Adapter<MessageThreadAdapter.Holder> {
    public interface OnOpenThreadListener {
        void onOpen(Message message);
    }

    private final List<Message> threads = new ArrayList<>();
    private List<Message> allThreads = new ArrayList<>();
    private OnOpenThreadListener listener;

    public void setListener(OnOpenThreadListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_thread, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Message msg = threads.get(position);
        holder.icon.setText(emoji(msg.getIconType()));
        holder.threadName.setText(msg.getSender());
        holder.threadPreview.setText(msg.getSubject() + " — " + msg.getPreview());
        holder.time.setText(msg.getTimeLabel());

        holder.badge.setVisibility(View.GONE);
        holder.alert.setVisibility(View.GONE);
        if (msg.isAlertBadge()) {
            holder.alert.setVisibility(View.VISIBLE);
        } else if (msg.getUnreadCount() > 0) {
            holder.badge.setVisibility(View.VISIBLE);
            holder.badge.setText(String.valueOf(msg.getUnreadCount()));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOpen(msg);
            }
        });
    }

    private static String emoji(String type) {
        if (type == null) {
            return "💬";
        }
        switch (type.toLowerCase(Locale.ROOT)) {
            case "admin":
                return "👔";
            case "ai":
                return "🤖";
            case "scolarite":
            case "scolarité":
                return "📋";
            case "direction":
                return "🏛";
            default:
                return "💬";
        }
    }

    @Override
    public int getItemCount() {
        return threads.size();
    }

    public void submitList(List<Message> list) {
        allThreads.clear();
        if (list != null) {
            allThreads.addAll(list);
        }
        threads.clear();
        threads.addAll(allThreads);
        notifyDataSetChanged();
    }

    public void filterByQuery(String raw) {
        String q = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        threads.clear();
        if (q.isEmpty()) {
            threads.addAll(allThreads);
        } else {
            for (Message m : allThreads) {
                if (contains(m.getSender(), q)
                        || contains(m.getSubject(), q)
                        || contains(m.getPreview(), q)) {
                    threads.add(m);
                }
            }
        }
        notifyDataSetChanged();
    }

    public int unreadTotal() {
        int n = 0;
        for (Message m : allThreads) {
            n += Math.max(0, m.getUnreadCount());
        }
        return n;
    }

    private static boolean contains(String hay, String needle) {
        return hay != null && hay.toLowerCase(Locale.ROOT).contains(needle);
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView icon;
        private final TextView threadName;
        private final TextView threadPreview;
        private final TextView time;
        private final TextView badge;
        private final TextView alert;

        Holder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.textThreadIcon);
            threadName = itemView.findViewById(R.id.textThreadName);
            threadPreview = itemView.findViewById(R.id.textThreadPreview);
            time = itemView.findViewById(R.id.textThreadTime);
            badge = itemView.findViewById(R.id.textThreadBadge);
            alert = itemView.findViewById(R.id.textThreadAlert);
        }
    }
}
