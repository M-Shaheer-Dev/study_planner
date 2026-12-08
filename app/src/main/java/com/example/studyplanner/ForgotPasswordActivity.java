
package com.example.studyplanner;

import android.os.Bundle;
import android.content.Intent;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etRecoveryEmail;
    Button btnRecover;
    TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etRecoveryEmail = findViewById(R.id.etRecoveryEmail);
        btnRecover = findViewById(R.id.btnRecover);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRecover.setOnClickListener(v -> {

            String email = etRecoveryEmail.getText()
                    .toString().trim();

            if (email.isEmpty()) {
                etRecoveryEmail.setError("Email is required");
            }
            else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etRecoveryEmail.setError("Enter a valid email");
            }
            else {

                // Check registered email
                String savedEmail = getSharedPreferences(
                        "UserData", MODE_PRIVATE)
                        .getString("email", "");

                if (!email.equals(savedEmail)) {
                    etRecoveryEmail.setError(
                            "Email is not registered");
                    return;
                }

                Toast.makeText(this,
                        "Password recovery initiated successfully",
                        Toast.LENGTH_LONG).show();

                // Navigate to Reset Password
                Intent intent = new Intent(
                        ForgotPasswordActivity.this,
                        ResetPasswordActivity.class);

                intent.putExtra("email", email);

                startActivity(intent);
            }
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }
}
