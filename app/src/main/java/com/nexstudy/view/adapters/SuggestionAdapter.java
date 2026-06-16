package com.nexstudy.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SuggestionAdapter extends RecyclerView.Adapter<SuggestionAdapter.Holder> {

    private final List<Map<String, Object>> items = new ArrayList<>();

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_suggestion_row, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Map<String, Object> row = items.get(position);
        holder.title.setText(str(row.get("title")));
        String sent = str(row.get("sentAt"));
        if (!sent.isEmpty()) {
            holder.meta.setVisibility(View.VISIBLE);
            holder.meta.setText(holder.itemView.getContext().getString(R.string.messages_suggestion_sent_fmt, sent));
        } else {
            holder.meta.setVisibility(View.GONE);
        }
        String st = str(row.get("status")).toLowerCase(Locale.ROOT);
        if ("traitee".equals(st) || "traitée".equals(st)) {
            holder.status.setText("✔ " + holder.itemView.getContext().getString(R.string.suggestion_status_traitee));
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.mint));
        } else {
            holder.status.setText("·· " + holder.itemView.getContext().getString(R.string.suggestion_status_en_cours));
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.sun));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<Map<String, Object>> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView meta;
        final TextView status;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textSuggestionTitle);
            meta = itemView.findViewById(R.id.textSuggestionMeta);
            status = itemView.findViewById(R.id.textSuggestionStatus);
        }
    }
}
