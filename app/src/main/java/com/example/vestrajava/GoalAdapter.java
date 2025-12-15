package com.example.vestrajava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GoalAdapter extends RecyclerView.Adapter<GoalAdapter.GoalViewHolder> {

    private List<Goal> goalList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Goal goal);
    }

    public GoalAdapter(List<Goal> goalList, OnItemClickListener listener) {
        this.goalList = goalList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_goal, parent, false);
        return new GoalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        Goal goal = goalList.get(position);
        holder.tvName.setText(goal.name);
        holder.tvAmount.setText(String.format("$%.0f / $%.0f", goal.savedAmount, goal.targetAmount));

        // Calculate Progress
        int progress = 0;
        if (goal.targetAmount > 0) {
            progress = (int) ((goal.savedAmount / goal.targetAmount) * 100);
        }
        holder.progressBar.setProgress(progress);
        holder.tvPercent.setText(progress + "%");

        // Edit Click
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(goal));
    }

    @Override
    public int getItemCount() {
        return goalList.size();
    }

    public static class GoalViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvPercent;
        ProgressBar progressBar;
        ImageView btnEdit;

        public GoalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvGoalName);
            tvAmount = itemView.findViewById(R.id.tvGoalAmount);
            tvPercent = itemView.findViewById(R.id.tvPercent);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}