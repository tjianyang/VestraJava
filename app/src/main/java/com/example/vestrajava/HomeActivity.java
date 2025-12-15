package com.example.vestrajava;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Initialize Database
        db = new DatabaseHelper(this);

        // --- Receive & Set User Name ---
        TextView tvUserName = findViewById(R.id.tvUserName);
        String userName = getIntent().getStringExtra("USER_NAME");

        if (userName != null && !userName.isEmpty()) {
            tvUserName.setText(userName);
        }

        // --- Bind Views ---
        ImageView ivSettings = findViewById(R.id.ivSettings);
        CardView cardBalance = findViewById(R.id.cardBalance);

        // Quick Action Buttons
        CardView btnIncome = findViewById(R.id.btnIncome);   // Pie Chart Icon
        CardView btnSavings = findViewById(R.id.btnSavings);
        CardView btnAccount = findViewById(R.id.btnAccount);
        CardView btnCourse = findViewById(R.id.btnCourse);

        // --- Navigation Logic ---

        // 1. Pie Chart Icon -> Opens Account Details (activity_account_details.xml)
        btnIncome.setOnClickListener(v -> {
            // NetFlowActivity loads R.layout.activity_account_details
            Intent intent = new Intent(HomeActivity.this, NetFlowActivity.class);
            startActivity(intent);
        });

        // 2. Total Balance Card -> Opens Account Details (Same as above)
        cardBalance.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, NetFlowActivity.class);
            startActivity(intent);
        });

        // 3. Savings Page
        btnSavings.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SavingsActivity.class);
            startActivity(intent);
        });

        // 4. Portfolio/Account Page
        btnAccount.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, PortfolioActivity.class);
            startActivity(intent);
        });

        // 5. Course Page
        btnCourse.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CourseActivity.class);
            startActivity(intent);
        });

        // 6. Settings Page
        ivSettings.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // Load data initially
        updateHomeData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHomeData();
    }

    private void updateHomeData() {
        // --- 1. Update Total Balance (Net Cash Flow) ---
        double inflow = db.getTotalInflow();
        double outflow = db.getTotalOutflow();
        double netBalance = inflow - outflow;

        TextView tvHomeTotalBalance = findViewById(R.id.tvHomeTotalBalance);
        tvHomeTotalBalance.setText(String.format("$ %.2f", netBalance));

        // --- 2. Update Goal Card ---
        TextView tvGoalTitle = findViewById(R.id.tvGoalTitle);
        TextView tvPercent = findViewById(R.id.tvHomeGoalPercent);
        TextView tvAmount = findViewById(R.id.tvHomeGoalAmount);

        List<Goal> goals = db.getAllGoals();

        if (!goals.isEmpty()) {
            Goal firstGoal = goals.get(0);

            tvGoalTitle.setText(firstGoal.name);
            tvAmount.setText(String.format("$%.0f / $%.0f", firstGoal.savedAmount, firstGoal.targetAmount));

            int progress = 0;
            if (firstGoal.targetAmount > 0) {
                progress = (int) ((firstGoal.savedAmount / firstGoal.targetAmount) * 100);
            }
            tvPercent.setText(progress + "%");
        } else {
            tvGoalTitle.setText("No Goals Set");
            tvPercent.setText("0%");
            tvAmount.setText("$0 / $0");
        }
    }
}