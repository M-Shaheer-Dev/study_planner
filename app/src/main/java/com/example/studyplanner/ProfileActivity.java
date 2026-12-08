
package com.example.studyplanner;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView tvName, tvInfoName, tvEmail, tvAvatar;
    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize TextViews
        tvName = findViewById(R.id.tvName);
        tvInfoName = findViewById(R.id.tvInfoName);
        tvEmail = findViewById(R.id.tvEmail);
        tvAvatar = findViewById(R.id.tvAvatar);

        btnLogout = findViewById(R.id.btnLogout);

        // Retrieve registered user information
        SharedPreferences preferences =
                getSharedPreferences("UserData", MODE_PRIVATE);

        String name = preferences.getString("name", "User");
        String email = preferences.getString("email", "");

        // Display user information
        tvName.setText(name);
        tvInfoName.setText(name);
        tvEmail.setText(email);

        // Display first letter of user's name
        if (name != null && !name.trim().isEmpty()) {
            tvAvatar.setText(
                    name.trim().substring(0, 1).toUpperCase()
            );
        } else {
            tvAvatar.setText("U");
        }

        // Logout button
        btnLogout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ProfileActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}
