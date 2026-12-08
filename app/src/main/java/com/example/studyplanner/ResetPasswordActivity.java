
package com.example.studyplanner;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {

    EditText etNewPassword, etConfirmNewPassword;
    Button btnResetPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword =
                findViewById(R.id.etConfirmNewPassword);

        btnResetPassword = findViewById(R.id.btnResetPassword);

        String email = getIntent().getStringExtra("email");

        btnResetPassword.setOnClickListener(v -> {

            String newPassword = etNewPassword.getText()
                    .toString();

            String confirmPassword =
                    etConfirmNewPassword.getText().toString();

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {

                Toast.makeText(this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
            }
            else if (newPassword.length() < 6) {

                etNewPassword.setError(
                        "Password must contain at least 6 characters");
            }
            else if (!newPassword.equals(confirmPassword)) {

                etConfirmNewPassword.setError(
                        "Passwords do not match");
            }
            else {

                // Update saved password
                getSharedPreferences(
                        "UserData", MODE_PRIVATE)
                        .edit()
                        .putString("password", newPassword)
                        .apply();

                Toast.makeText(this,
                        "Password updated successfully",
                        Toast.LENGTH_SHORT).show();

                // Return to Login
                Intent intent = new Intent(
                        ResetPasswordActivity.this,
                        LoginActivity.class);

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP);

                startActivity(intent);
                finish();
            }
        });
    }
}
