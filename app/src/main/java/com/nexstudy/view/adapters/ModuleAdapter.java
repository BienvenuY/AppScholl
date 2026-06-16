package com.nexstudy.view.adapters;

import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.nexstudy.R;
import com.nexstudy.model.Module;

import java.util.ArrayList;
import java.util.List;

public class ModuleAdapter extends RecyclerView.Adapter<ModuleAdapter.ModuleViewHolder> {
    private final List<Module> modules = new ArrayList<>();

    @NonNull
    @Override
    public ModuleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_module_dashboard, parent, false);
        return new ModuleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ModuleViewHolder holder, int position) {
        Module module = modules.get(position);
        holder.moduleName.setText(module.getName());
        holder.moduleGrade.setText(String.format("%.1f/20", module.getGrade()));
        holder.moduleProgress.setProgress(module.getProgressPercent());

        int barColor;
        if (module.getGrade() < 10f) {
            barColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.fire);
        } else if (module.getGrade() < 12f) {
            barColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.sun);
        } else if (module.getGrade() < 14f) {
            barColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.ice);
        } else {
            barColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.mint);
        }
        holder.moduleGrade.setTextColor(barColor);
        holder.moduleProgress.setProgressTintList(ColorStateList.valueOf(barColor));

        if (TextUtils.isEmpty(module.getSubtitle())) {
            holder.moduleSubtitle.setVisibility(View.GONE);
        } else {
            holder.moduleSubtitle.setVisibility(View.VISIBLE);
            holder.moduleSubtitle.setText(module.getSubtitle());
        }

        if (TextUtils.isEmpty(module.getTag())) {
            holder.moduleTag.setVisibility(View.GONE);
        } else {
            holder.moduleTag.setVisibility(View.VISIBLE);
            holder.moduleTag.setText(module.getTag());
        }
    }

    @Override
    public int getItemCount() {
        return modules.size();
    }

    public void submitList(List<Module> list) {
        modules.clear();
        modules.addAll(list);
        notifyDataSetChanged();
    }

    static class ModuleViewHolder extends RecyclerView.ViewHolder {
        private final TextView moduleName;
        private final TextView moduleSubtitle;
        private final TextView moduleTag;
        private final TextView moduleGrade;
        private final ProgressBar moduleProgress;

        ModuleViewHolder(@NonNull View itemView) {
            super(itemView);
            moduleName = itemView.findViewById(R.id.textModuleName);
            moduleSubtitle = itemView.findViewById(R.id.textModuleSubtitle);
            moduleTag = itemView.findViewById(R.id.textModuleTag);
            moduleGrade = itemView.findViewById(R.id.textModuleGrade);
            moduleProgress = itemView.findViewById(R.id.progressModule);
        }
    }
}
