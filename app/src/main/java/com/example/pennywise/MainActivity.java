
package com.example.pennywise;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    TextView txtBalance, txtIncome, txtExpenses;

    Button btnAddIncome;
    Button btnAddExpense;
    Button btnTransactionHistory;
    Button btnAI;
    Button btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        txtBalance = findViewById(R.id.txtBalance);
        txtIncome = findViewById(R.id.txtIncome);
        txtExpenses = findViewById(R.id.txtExpenses);

        btnAddIncome = findViewById(R.id.btnAddIncome);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnTransactionHistory = findViewById(R.id.btnTransactionHistory);
        btnAI = findViewById(R.id.btnAI);
        btnSettings = findViewById(R.id.btnSettings);

        btnAddIncome.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AddIncomeActivity.class
            ));
        });

        btnAddExpense.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AddExpenseActivity.class
            ));
        });

        btnTransactionHistory.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    TransactionHistoryActivity.class
            ));
        });

        btnAI.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AIActivity.class
            ));
        });

        btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    SettingsActivity.class
            ));
        });

        updateDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboard();
    }

    private void updateDashboard() {

        double income = databaseHelper.getTotalIncome();
        double expenses = databaseHelper.getTotalExpenses();
        double balance = income - expenses;

        txtIncome.setText(String.format(
                Locale.getDefault(),
                "Rs. %.2f",
                income
        ));

        txtExpenses.setText(String.format(
                Locale.getDefault(),
                "Rs. %.2f",
                expenses
        ));

        txtBalance.setText(String.format(
                Locale.getDefault(),
                "Rs. %.2f",
                balance
        ));
    }
}
