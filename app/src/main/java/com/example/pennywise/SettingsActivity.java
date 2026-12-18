
package com.example.pennywise;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    Button btnResetData;
    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        databaseHelper = new DatabaseHelper(this);

        btnResetData = findViewById(R.id.btnResetData);
        btnLogout = findViewById(R.id.btnLogout);

        btnResetData.setOnClickListener(v -> showResetDialog());

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showResetDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Reset All Data?")
                .setMessage("Are you sure you want to delete all transactions? This action cannot be undone.")
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Reset", (dialog, which) -> {

                    boolean deleted = databaseHelper.clearAllTransactions();

                    if (deleted) {
                        Toast.makeText(
                                this,
                                "All transactions deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {
                        Toast.makeText(
                                this,
                                "Unable to reset data.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }

    private void showLogoutDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Logout?")
                .setMessage("Are you sure you want to logout?")
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Logout", (dialog, which) -> {

                    Intent intent = new Intent(
                            SettingsActivity.this,
                            LoginActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                })
                .show();
    }
}
