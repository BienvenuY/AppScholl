package com.nexstudy.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ScheduleDayAdapter extends RecyclerView.Adapter<ScheduleDayAdapter.Holder> {

    private final List<Map<String, Object>> days = new ArrayList<>();
    private final LayoutInflater inflater;

    public ScheduleDayAdapter(LayoutInflater inflater) {
        this.inflater = inflater;
    }

    @SuppressWarnings("unchecked")
    public void submitDays(List<Map<String, Object>> list) {
        days.clear();
        if (list != null) {
            days.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = inflater.inflate(R.layout.item_schedule_day, parent, false);
        return new Holder(v);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Map<String, Object> day = days.get(position);
        holder.dayLabel.setText(str(day.get("label")));
        holder.slotsWrap.removeAllViews();
        Object raw = day.get("slots");
        if (!(raw instanceof List)) {
            return;
        }
        for (Object o : (List<Object>) raw) {
            if (!(o instanceof Map)) {
                continue;
            }
            Map<String, Object> slot = (Map<String, Object>) o;
            View row = inflater.inflate(R.layout.item_schedule_slot, holder.slotsWrap, false);
            TextView tt = row.findViewById(R.id.textSlotTime);
            TextView ti = row.findViewById(R.id.textSlotTitle);
            TextView tr = row.findViewById(R.id.textSlotRoom);
            tt.setText(str(slot.get("start")) + " – " + str(slot.get("end")));
            ti.setText(str(slot.get("title")));
            tr.setText(str(slot.get("room")));
            holder.slotsWrap.addView(row);
        }
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView dayLabel;
        final LinearLayout slotsWrap;

        Holder(@NonNull View itemView) {
            super(itemView);
            dayLabel = itemView.findViewById(R.id.textScheduleDayLabel);
            slotsWrap = itemView.findViewById(R.id.scheduleSlotsContainer);
        }
    }
}
