package com.example.vestrajava;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PortfolioActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_portfolio);

        // Back Button
        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> finish());

        // Settings Button (Optional)
        findViewById(R.id.ivSettings).setOnClickListener(v -> {
            Intent intent = new Intent(PortfolioActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // Papertrade Button
        findViewById(R.id.btnPapertrade).setOnClickListener(v ->
                Toast.makeText(this, "Opening Papertrade...", Toast.LENGTH_SHORT).show()
        );
    }
}