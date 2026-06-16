package com.nexstudy.view.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AbsenceTileAdapter extends RecyclerView.Adapter<AbsenceTileAdapter.Holder> {

    private final List<Map<String, Object>> items = new ArrayList<>();

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_absence_tile, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Map<String, Object> row = items.get(position);
        String code = str(row.get("shortCode"));
        if (code.isEmpty()) {
            code = str(row.get("moduleId")).replaceAll("[^A-Z]", "");
        }
        holder.shortLbl.setText(code);
        int used = parseIntFlexible(row.get("usedSessions"));
        int max = parseIntFlexible(row.get("maxSessions"));
        if (max <= 0) {
            max = 4;
        }
        if (used < 0) {
            used = 0;
        }
        holder.count.setText(String.valueOf(used));
        holder.maxLbl.setText(holder.itemView.getContext().getString(R.string.absence_max_sessions, max));
        int pct = max > 0 ? Math.round(100f * used / max) : 0;
        holder.bar.setProgress(Math.min(100, pct));
        int accent = accent(holder.itemView, used, max);
        holder.count.setTextColor(accent);
        holder.bar.setProgressTintList(ColorStateList.valueOf(accent));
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

    private static int accent(View v, int used, int max) {
        float r = max > 0 ? (float) used / max : 0;
        int ice = ContextCompat.getColor(v.getContext(), R.color.ice);
        int mint = ContextCompat.getColor(v.getContext(), R.color.mint);
        int sun = ContextCompat.getColor(v.getContext(), R.color.sun);
        int fire = ContextCompat.getColor(v.getContext(), R.color.fire);
        if (used == 0) {
            return ice;
        }
        if (r <= 0.25f) {
            return mint;
        }
        if (r <= 0.6f) {
            return sun;
        }
        return fire;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static int parseIntFlexible(Object o) {
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(o));
        } catch (Exception e) {
            return 0;
        }
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView shortLbl;
        final TextView count;
        final TextView maxLbl;
        final ProgressBar bar;

        Holder(@NonNull View itemView) {
            super(itemView);
            shortLbl = itemView.findViewById(R.id.textAbsenceShort);
            count = itemView.findViewById(R.id.textAbsenceCount);
            maxLbl = itemView.findViewById(R.id.textAbsenceMax);
            bar = itemView.findViewById(R.id.progressAbsence);
        }
    }
}
