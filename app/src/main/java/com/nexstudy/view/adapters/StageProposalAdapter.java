package com.nexstudy.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StageProposalAdapter extends RecyclerView.Adapter<StageProposalAdapter.Holder> {

    private final List<Map<String, Object>> items = new ArrayList<>();

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stage_proposal_row, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Map<String, Object> row = items.get(position);
        holder.company.setText(str(row.get("company")));
        holder.role.setText(str(row.get("role")));
        holder.reason.setText(str(row.get("reason")));
        int m = (int) Math.round(num(row.get("matchPercent")));
        m = Math.max(0, Math.min(100, m));
        holder.match.setText(holder.itemView.getContext().getString(R.string.ai_stage_match_fmt, m));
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

    static class Holder extends RecyclerView.ViewHolder {
        final TextView company;
        final TextView match;
        final TextView role;
        final TextView reason;

        Holder(@NonNull View itemView) {
            super(itemView);
            company = itemView.findViewById(R.id.textProposalCompany);
            match = itemView.findViewById(R.id.textProposalMatch);
            role = itemView.findViewById(R.id.textProposalRole);
            reason = itemView.findViewById(R.id.textProposalReason);
        }
    }
}
