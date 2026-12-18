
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

public class AddIncomeActivity extends AppCompatActivity {

    EditText edtIncomeTitle;
    EditText edtIncomeAmount;
    EditText edtIncomeDate;
    EditText edtIncomeNote;

    Spinner spinnerIncomeCategory;
    Button btnSaveIncome;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_income);

        databaseHelper = new DatabaseHelper(this);

        edtIncomeTitle = findViewById(R.id.edtIncomeTitle);
        edtIncomeAmount = findViewById(R.id.edtIncomeAmount);
        edtIncomeDate = findViewById(R.id.edtIncomeDate);
        edtIncomeNote = findViewById(R.id.edtIncomeNote);

        spinnerIncomeCategory = findViewById(R.id.spinnerIncomeCategory);
        btnSaveIncome = findViewById(R.id.btnSaveIncome);

        String[] categories = {
                "Salary",
                "Business",
                "Freelancing",
                "Investment",
                "Gift",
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

        spinnerIncomeCategory.setAdapter(adapter);

        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        edtIncomeDate.setText(today);

        btnSaveIncome.setOnClickListener(v -> saveIncome());
    }

    private void saveIncome() {

        String title = edtIncomeTitle.getText().toString().trim();
        String amountText = edtIncomeAmount.getText().toString().trim();
        String category = spinnerIncomeCategory.getSelectedItem().toString();
        String date = edtIncomeDate.getText().toString().trim();
        String note = edtIncomeNote.getText().toString().trim();

        if (title.isEmpty()) {
            edtIncomeTitle.setError("Please enter income title");
            edtIncomeTitle.requestFocus();
            return;
        }

        if (amountText.isEmpty()) {
            edtIncomeAmount.setError("Please enter amount");
            edtIncomeAmount.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            edtIncomeDate.setError("Please enter date");
            edtIncomeDate.requestFocus();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                edtIncomeAmount.setError("Amount must be greater than zero");
                edtIncomeAmount.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {
            edtIncomeAmount.setError("Enter a valid amount");
            edtIncomeAmount.requestFocus();
            return;
        }

        boolean inserted = databaseHelper.addTransaction(
                title,
                amount,
                "INCOME",
                category,
                date,
                note
        );

        if (inserted) {

            Toast.makeText(
                    this,
                    "Income saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save income. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
