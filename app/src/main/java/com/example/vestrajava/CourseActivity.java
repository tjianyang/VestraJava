package com.example.vestrajava;

import android.content.Intent; // Import Intent
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class CourseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course);

        // Back Button Logic
        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> finish());

        // --- Settings Button Logic ---
        ImageView ivSettings = findViewById(R.id.ivSettings);
        ivSettings.setOnClickListener(v -> {
            Intent intent = new Intent(CourseActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // Resume Button Logic
        findViewById(R.id.btnResume).setOnClickListener(v ->
                Toast.makeText(CourseActivity.this, "Resuming Course...", Toast.LENGTH_SHORT).show()
        );
    }
}