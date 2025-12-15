package com.example.vestrajava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class IncomeAdapter extends RecyclerView.Adapter<IncomeAdapter.IncomeViewHolder> {

    private List<CashFlow> incomeList;

    public IncomeAdapter(List<CashFlow> incomeList) {
        this.incomeList = incomeList;
    }

    @NonNull
    @Override
    public IncomeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_goal, parent, false);
        // Note: We are reusing item_goal.xml for simplicity.
        // ideally, you create a dedicated item_income.xml if you want different styling.
        return new IncomeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IncomeViewHolder holder, int position) {
        CashFlow cashFlow = incomeList.get(position);

        // Assuming your CashFlow class (or database query) returns source and amount
        // If you haven't updated the Goal/CashFlow model yet, we might need to adjust this.
        // For now, we will map "source" to the name field.

        // Since we are reusing the layout, we might need to hide the progress bar
        holder.tvName.setText(cashFlow.source != null ? cashFlow.source : "Income");
        holder.tvAmount.setText(String.format("$ %.2f", cashFlow.amount));

        // Hide elements we don't need from the goal layout
        holder.progressBar.setVisibility(View.GONE);
        holder.tvPercent.setVisibility(View.GONE);
        holder.btnEdit.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return incomeList.size();
    }

    public static class IncomeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvPercent;
        View progressBar, btnEdit;

        public IncomeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvGoalName);
            tvAmount = itemView.findViewById(R.id.tvGoalAmount);
            tvPercent = itemView.findViewById(R.id.tvPercent);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}