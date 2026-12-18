package com.example.pennywise;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class TransactionHistoryActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    ListView listTransactions;
    TextView txtEmptyHistory;

    ArrayList<String> transactionList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_history);

        databaseHelper = new DatabaseHelper(this);

        listTransactions = findViewById(R.id.listTransactions);
        txtEmptyHistory = findViewById(R.id.txtEmptyHistory);

        transactionList = new ArrayList<>();

        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                transactionList
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {

                TextView textView = (TextView) super.getView(
                        position, convertView, parent
                );

                textView.setTextColor(Color.rgb(23, 37, 84));
                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                textView.setTypeface(null, Typeface.BOLD);
                textView.setPadding(22, 20, 22, 20);

                GradientDrawable background = new GradientDrawable();
                background.setColor(Color.WHITE);
                background.setCornerRadius(18);

                textView.setBackground(background);
                textView.setLineSpacing(8, 1.0f);

                return textView;
            }
        };

        listTransactions.setAdapter(adapter);

        loadTransactions();
    }

    private void loadTransactions() {

        transactionList.clear();

        Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                "SELECT title, amount, type, category, date " +
                        "FROM transactions ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {

            do {
                String title = cursor.getString(0);
                double amount = cursor.getDouble(1);
                String type = cursor.getString(2);
                String category = cursor.getString(3);
                String date = cursor.getString(4);

                String sign = type.equalsIgnoreCase("INCOME")
                        ? "+ "
                        : "- ";

                String transaction = title
                        + "\n"
                        + sign + String.format(
                        Locale.getDefault(),
                        "Rs. %.2f",
                        amount
                )
                        + "\n"
                        + category + "  •  " + date;

                transactionList.add(transaction);

            } while (cursor.moveToNext());

        }

        cursor.close();

        adapter.notifyDataSetChanged();

        if (transactionList.isEmpty()) {
            txtEmptyHistory.setVisibility(View.VISIBLE);
            listTransactions.setVisibility(View.GONE);
        } else {
            txtEmptyHistory.setVisibility(View.GONE);
            listTransactions.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && adapter != null) {
            loadTransactions();
        }
    }
}
