package com.example.vestrajava;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class IncomeActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvTotalIncome, tvEmptyState;
    private RecyclerView rvIncomeSources;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_income);

        db = new DatabaseHelper(this);

        // Bind Views
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        rvIncomeSources = findViewById(R.id.rvIncomeSources);
        rvIncomeSources.setLayoutManager(new LinearLayoutManager(this));

        // Back Button
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // Settings Button
        findViewById(R.id.ivSettings).setOnClickListener(v -> {
            Intent intent = new Intent(IncomeActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // Add Button
        findViewById(R.id.btnAdd).setOnClickListener(v -> showAddIncomeDialog());

        loadIncomeData();
    }

    private void loadIncomeData() {
        // 1. Calculate Total Income for Header
        double totalIncome = db.getTotalInflow();
        tvTotalIncome.setText(String.format("$ %.2f", totalIncome));

        // 2. Load List (Placeholder logic until we confirm your CashFlow model)
        // For now, we update the empty state logic
        if (totalIncome == 0) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvIncomeSources.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvIncomeSources.setVisibility(View.VISIBLE);

            // TODO: Once you create the CashFlow class, uncomment this:
            // List<CashFlow> list = db.getAllIncomeTransactions();
            // IncomeAdapter adapter = new IncomeAdapter(list);
            // rvIncomeSources.setAdapter(adapter);
        }
    }

    private void showAddIncomeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Income Source");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etSource = new EditText(this);
        etSource.setHint("Source Name (e.g. Salary)");
        layout.addView(etSource);

        final EditText etAmount = new EditText(this);
        etAmount.setHint("Amount");
        etAmount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etAmount);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String source = etSource.getText().toString();
            String amountStr = etAmount.getText().toString();

            if (!source.isEmpty() && !amountStr.isEmpty()) {
                // Save to DB with Source Name
                db.addCashFlow(Double.parseDouble(amountStr), "IN", source);
                loadIncomeData();
                Toast.makeText(this, "Income Added", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}