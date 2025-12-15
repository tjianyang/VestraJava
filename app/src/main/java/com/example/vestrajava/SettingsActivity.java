package com.example.vestrajava;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class SettingsActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // 1. Initialize Database
        db = new DatabaseHelper(this);

        // 2. Bind Views
        ImageView ivBack = findViewById(R.id.ivBack);

        // Profile Header Views
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);

        // Edit Form Views
        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etEmail);

        LinearLayout btnChangePassword = findViewById(R.id.btnChangePassword);
        CardView btnLogout = findViewById(R.id.btnLogout);

        // 3. Load User Data
        // NOTE: In a real app, you would retrieve the logged-in email from SharedPreferences.
        // For this demo, we will use the default email or the one entered in Register.
        String currentEmail = "example@gmail.com";

        // Fetch name from Database
        String currentName = db.getUserName(currentEmail);

        // If user exists in DB, update the UI
        if (!currentName.equals("User")) {
            tvProfileName.setText(currentName);
            tvProfileEmail.setText(currentEmail);
            etName.setText(currentName);
            etEmail.setText(currentEmail);
        }

        // 4. Back Button
        ivBack.setOnClickListener(v -> finish());

        // 5. Save Changes Logic
        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String newName = etName.getText().toString();
            String newEmail = etEmail.getText().toString();

            // Here you would add db.updateUser(newName, newEmail) logic
            tvProfileName.setText(newName);
            tvProfileEmail.setText(newEmail);

            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
        });

        // 6. Change Password Click
        btnChangePassword.setOnClickListener(v ->
                Toast.makeText(this, "Change Password Clicked", Toast.LENGTH_SHORT).show()
        );

        // 7. Logout Logic
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            // Clear back stack so user can't go back to settings
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}