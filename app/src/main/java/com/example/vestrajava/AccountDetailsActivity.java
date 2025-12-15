package com.example.vestrajava;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AccountDetailsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvNetCashFlow, tvInflowAmount, tvOutflowAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_details);

        // 1. Initialize Database
        db = new DatabaseHelper(this);

        // 2. Bind Views (Ensure these IDs exist in activity_account_details.xml)
        tvNetCashFlow = findViewById(R.id.tvNetCashFlow);
        tvInflowAmount = findViewById(R.id.tvInflowAmount);
        tvOutflowAmount = findViewById(R.id.tvOutflowAmount);

        // 3. Back Button
        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> finish());

        // 4. Add Buttons Logic
        // Inflow (Green Arrow Section)
        findViewById(R.id.btnAddInflow).setOnClickListener(v -> showAddDialog("IN"));

        // Outflow (Blue Arrow Section)
        findViewById(R.id.btnAddOutflow).setOnClickListener(v -> showAddDialog("OUT"));

        // 5. Load Data Initially
        updateCashFlow();
    }

    private void updateCashFlow() {
        // Fetch totals from Database
        double inflow = db.getTotalInflow();
        double outflow = db.getTotalOutflow();
        double net = inflow - outflow;

        // Update UI
        tvInflowAmount.setText(String.format("$ %.2f", inflow));
        tvOutflowAmount.setText(String.format("$ %.2f", outflow));

        // Format Net Cash Flow (Green for positive, Red for negative)
        if (net >= 0) {
            tvNetCashFlow.setText(String.format("+ $ %.2f", net));
            tvNetCashFlow.setTextColor(getResources().getColor(android.R.color.holo_green_light));
        } else {
            tvNetCashFlow.setText(String.format("- $ %.2f", Math.abs(net)));
            tvNetCashFlow.setTextColor(getResources().getColor(android.R.color.holo_red_light));
        }
    }

    // --- Helper to show Popup Dialog ---
    private void showAddDialog(String type) {
        String title = (type.equals("IN")) ? "Add Income" : "Add Expense";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);

        // Input Field
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Amount");
        builder.setView(input);

        // Add Button
        builder.setPositiveButton("Add", (dialog, which) -> {
            String amtStr = input.getText().toString();
            if (!amtStr.isEmpty()) {
                // Save to Database (We use "General" as the source name for quick adds)
                db.addCashFlow(Double.parseDouble(amtStr), type, "General");

                updateCashFlow(); // Refresh UI
                Toast.makeText(this, "Transaction Added", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCashFlow(); // Refresh data when returning to this screen
    }
}