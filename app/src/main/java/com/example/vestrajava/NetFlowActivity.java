package com.example.vestrajava;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class NetFlowActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvNetCashFlow, tvInflowAmount, tvOutflowAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. FIX: Point to the correct XML file (activity_account_details.xml)
        setContentView(R.layout.activity_account_details);

        db = new DatabaseHelper(this);

        // Bind Views
        tvNetCashFlow = findViewById(R.id.tvNetCashFlow);
        tvInflowAmount = findViewById(R.id.tvInflowAmount);
        tvOutflowAmount = findViewById(R.id.tvOutflowAmount);

        // Settings Button binding
        ImageView ivSettings = findViewById(R.id.ivSettings); // Bind the Settings button

        // Back Button
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // Add Inflow/Outflow Buttons
        findViewById(R.id.btnAddInflow).setOnClickListener(v -> showAddDialog("IN"));
        findViewById(R.id.btnAddOutflow).setOnClickListener(v -> showAddDialog("OUT"));

        // 2. Make "View Income" text clickable
        findViewById(R.id.tvViewIncome).setOnClickListener(v -> {
            Intent intent = new Intent(NetFlowActivity.this, IncomeActivity.class);
            startActivity(intent);
        });

        // 3. Add Settings button logic (for completeness)
        if (ivSettings != null) {
            ivSettings.setOnClickListener(v -> {
                Intent intent = new Intent(NetFlowActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        }

        // Load Data
        updateCashFlow();
    }

    private void updateCashFlow() {
        double inflow = db.getTotalInflow();
        double outflow = db.getTotalOutflow();
        double net = inflow - outflow;

        tvInflowAmount.setText(String.format("$ %.2f", inflow));
        tvOutflowAmount.setText(String.format("$ %.2f", outflow));

        if (net >= 0) {
            tvNetCashFlow.setText(String.format("+ $ %.2f", net));
            tvNetCashFlow.setTextColor(getResources().getColor(android.R.color.holo_green_light));
        } else {
            tvNetCashFlow.setText(String.format("- $ %.2f", Math.abs(net)));
            tvNetCashFlow.setTextColor(getResources().getColor(android.R.color.holo_red_light));
        }
    }

    private void showAddDialog(String type) {
        String title = (type.equals("IN")) ? "Add Income" : "Add Expense";
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Amount");
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String amtStr = input.getText().toString();
            if (!amtStr.isEmpty()) {
                db.addCashFlow(Double.parseDouble(amtStr), type, "General");
                updateCashFlow();
                Toast.makeText(this, "Transaction Added", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCashFlow();
    }
}