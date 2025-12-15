package com.example.vestrajava;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SavingsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private GoalAdapter adapter;
    private TextView tvTotalSaved;
    private TextView tvEmptyState; // 1. Added Empty State Variable
    private List<Goal> goalList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_savings);

        // 1. Initialize Database
        db = new DatabaseHelper(this);

        // 2. Bind Views
        tvTotalSaved = findViewById(R.id.tvTotalSaved);
        tvEmptyState = findViewById(R.id.tvEmptyState); // 2. Bind the Empty State View
        recyclerView = findViewById(R.id.recyclerViewGoals);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 3. Back Button
        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> finish());

        // 4. Settings Button (Optional)
        findViewById(R.id.ivSettings).setOnClickListener(v -> {
            Intent intent = new Intent(SavingsActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // 5. Add Goal Button
        findViewById(R.id.btnAdd).setOnClickListener(v -> showAddGoalDialog());

        // 6. Load Data
        loadGoals();
    }

    private void loadGoals() {
        // Fetch goals from database
        goalList = db.getAllGoals();

        // 3. Toggle Visibility based on list size
        if (goalList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        // Setup Adapter
        adapter = new GoalAdapter(goalList, new GoalAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Goal goal) {
                showEditAmountDialog(goal);
            }
        });
        recyclerView.setAdapter(adapter);

        // Update Total Saved Header
        double total = db.getTotalSaved();
        tvTotalSaved.setText(String.format("$ %.2f", total));
    }

    // --- Dialog to Create New Goal ---
    private void showAddGoalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Goal");

        // Layout for Dialog
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etName = new EditText(this);
        etName.setHint("Goal Name (e.g. Car)");
        layout.addView(etName);

        final EditText etTarget = new EditText(this);
        etTarget.setHint("Target Amount (e.g. 5000)");
        etTarget.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etTarget);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = etName.getText().toString();
            String targetStr = etTarget.getText().toString();

            if (!name.isEmpty() && !targetStr.isEmpty()) {
                db.addGoal(name, Double.parseDouble(targetStr));
                loadGoals(); // Refresh list to show new goal
                Toast.makeText(this, "Goal Added!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // --- Dialog to Add/Deduct Money ---
    private void showEditAmountDialog(Goal goal) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update " + goal.name);
        builder.setMessage("Current Saved: $" + goal.savedAmount + "\n\nEnter amount to add or deduct:");

        final EditText etAmount = new EditText(this);
        etAmount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etAmount.setHint("Amount (e.g. 100)");
        builder.setView(etAmount);

        // "Add" Button
        builder.setPositiveButton("Add (+)", (dialog, which) -> {
            String amtStr = etAmount.getText().toString();
            if (!amtStr.isEmpty()) {
                double amount = Double.parseDouble(amtStr);
                db.updateGoalAmount(goal.id, goal.savedAmount + amount);
                loadGoals(); // Refresh UI
                Toast.makeText(this, "Amount Added", Toast.LENGTH_SHORT).show();
            }
        });

        // "Deduct" Button
        builder.setNegativeButton("Deduct (-)", (dialog, which) -> {
            String amtStr = etAmount.getText().toString();
            if (!amtStr.isEmpty()) {
                double amount = Double.parseDouble(amtStr);
                double newAmount = goal.savedAmount - amount;
                if(newAmount < 0) newAmount = 0; // Prevent negative savings

                db.updateGoalAmount(goal.id, newAmount);
                loadGoals(); // Refresh UI
                Toast.makeText(this, "Amount Deducted", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNeutralButton("Cancel", null);

        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGoals(); // Refresh data if we come back to this page
    }
}