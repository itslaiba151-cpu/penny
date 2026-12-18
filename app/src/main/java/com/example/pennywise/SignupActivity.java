
package com.example.pennywise;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    EditText edtSignupName;
    EditText edtSignupEmail;
    EditText edtSignupPassword;
    EditText edtConfirmPassword;

    Button btnSignup;
    TextView txtGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        edtSignupName = findViewById(R.id.edtSignupName);
        edtSignupEmail = findViewById(R.id.edtSignupEmail);
        edtSignupPassword = findViewById(R.id.edtSignupPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnSignup = findViewById(R.id.btnSignup);
        txtGoToLogin = findViewById(R.id.txtGoToLogin);

        btnSignup.setOnClickListener(v -> registerUser());

        txtGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(
                    SignupActivity.this,
                    LoginActivity.class
            ));
            finish();
        });
    }

    private void registerUser() {

        String name = edtSignupName.getText().toString().trim();
        String email = edtSignupEmail.getText().toString().trim();
        String password = edtSignupPassword.getText().toString();
        String confirmPassword = edtConfirmPassword.getText().toString();

        if (name.isEmpty()) {
            edtSignupName.setError("Enter your name");
            return;
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {
            edtSignupEmail.setError("Enter a valid email");
            return;
        }

        if (password.length() < 6) {
            edtSignupPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError("Passwords do not match");
            return;
        }

        SharedPreferences preferences =
                getSharedPreferences("PennyWiseUser", MODE_PRIVATE);

        preferences.edit()
                .putString("name", name)
                .putString("email", email)
                .putString("password", password)
                .apply();

        Toast.makeText(
                this,
                "Account created successfully! Please login.",
                Toast.LENGTH_LONG
        ).show();

        Intent intent = new Intent(
                SignupActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
    }
}
