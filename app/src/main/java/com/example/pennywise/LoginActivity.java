
package com.example.pennywise;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText edtLoginEmail, edtLoginPassword;
    Button btnLogin;
    TextView txtGoToSignup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtLoginEmail = findViewById(R.id.edtLoginEmail);
        edtLoginPassword = findViewById(R.id.edtLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtGoToSignup = findViewById(R.id.txtGoToSignup);

        btnLogin.setOnClickListener(v -> loginUser());

        txtGoToSignup.setOnClickListener(v -> {
            startActivity(new Intent(
                    LoginActivity.this,
                    SignupActivity.class
            ));
        });
    }

    private void loginUser() {

        String email = edtLoginEmail.getText().toString().trim();
        String password = edtLoginPassword.getText().toString().trim();

        if (email.isEmpty()) {
            edtLoginEmail.setError("Enter your email");
            return;
        }

        if (password.isEmpty()) {
            edtLoginPassword.setError("Enter your password");
            return;
        }

        SharedPreferences preferences =
                getSharedPreferences("PennyWiseUser", MODE_PRIVATE);

        String savedEmail = preferences.getString("email", "");
        String savedPassword = preferences.getString("password", "");

        if (email.equals(savedEmail) && password.equals(savedPassword)
                && !savedEmail.isEmpty()) {

            Toast.makeText(
                    this,
                    "Login successful!",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    LoginActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);

        } else {
            Toast.makeText(
                    this,
                    "Invalid email or password. Please sign up first.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
