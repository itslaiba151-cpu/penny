
package com.example.pennywise;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    EditText edtExpenseTitle;
    EditText edtExpenseAmount;
    EditText edtExpenseDate;
    EditText edtExpenseNote;

    Spinner spinnerExpenseCategory;
    Button btnSaveExpense;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        databaseHelper = new DatabaseHelper(this);

        edtExpenseTitle = findViewById(R.id.edtExpenseTitle);
        edtExpenseAmount = findViewById(R.id.edtExpenseAmount);
        edtExpenseDate = findViewById(R.id.edtExpenseDate);
        edtExpenseNote = findViewById(R.id.edtExpenseNote);

        spinnerExpenseCategory = findViewById(R.id.spinnerExpenseCategory);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);

        String[] categories = {
                "Food",
                "Transport",
                "Shopping",
                "Bills",
                "Education",
                "Health",
                "Entertainment",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerExpenseCategory.setAdapter(adapter);

        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        edtExpenseDate.setText(today);

        btnSaveExpense.setOnClickListener(v -> saveExpense());
    }

    private void saveExpense() {

        String title = edtExpenseTitle.getText().toString().trim();
        String amountText = edtExpenseAmount.getText().toString().trim();
        String category = spinnerExpenseCategory.getSelectedItem().toString();
        String date = edtExpenseDate.getText().toString().trim();
        String note = edtExpenseNote.getText().toString().trim();

        if (title.isEmpty()) {
            edtExpenseTitle.setError("Please enter expense title");
            edtExpenseTitle.requestFocus();
            return;
        }

        if (amountText.isEmpty()) {
            edtExpenseAmount.setError("Please enter amount");
            edtExpenseAmount.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            edtExpenseDate.setError("Please enter date");
            edtExpenseDate.requestFocus();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                edtExpenseAmount.setError(
                        "Amount must be greater than zero"
                );
                edtExpenseAmount.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {
            edtExpenseAmount.setError("Enter a valid amount");
            edtExpenseAmount.requestFocus();
            return;
        }

        boolean inserted = databaseHelper.addTransaction(
                title,
                amount,
                "EXPENSE",
                category,
                date,
                note
        );

        if (inserted) {

            Toast.makeText(
                    this,
                    "Expense saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save expense. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
