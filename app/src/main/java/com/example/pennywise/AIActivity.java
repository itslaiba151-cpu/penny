package com.example.pennywise;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AIActivity extends AppCompatActivity {

    private EditText etQuestion;
    private Button btnSendQuestion;
    private TextView txtAIResponse;

    private DatabaseHelper databaseHelper;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private static final String API_URL =
            "https://penny-wise-backend-omega.vercel.app/ask-ai";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai);

        etQuestion = findViewById(R.id.etQuestion);
        btnSendQuestion = findViewById(R.id.btnSendQuestion);
        txtAIResponse = findViewById(R.id.txtAIResponse);

        databaseHelper = new DatabaseHelper(this);

        Log.e("PennyWiseAI", "AI Activity Started");

        btnSendQuestion.setOnClickListener(v -> {

            String question = etQuestion.getText()
                    .toString().trim();

            if (question.isEmpty()) {
                etQuestion.setError("Please enter your question");
                return;
            }

            btnSendQuestion.setEnabled(false);
            txtAIResponse.setText("PennyWise AI is thinking...");

            executor.execute(() -> askGemini(question));
        });
    }

    private void askGemini(String question) {

        HttpURLConnection connection = null;

        try {
            double income = databaseHelper.getTotalIncome();
            double expenses = databaseHelper.getTotalExpenses();
            double balance = databaseHelper.getBalance();

            JSONObject request = new JSONObject();

            request.put("question", question);
            request.put("income", income);
            request.put("expenses", expenses);
            request.put("balance", balance);

            Log.e("PennyWiseAI", "Sending: " + request);

            URL url = new URL(API_URL);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setConnectTimeout(20000);
            connection.setReadTimeout(60000);
            connection.setDoOutput(true);

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            try (OutputStream output = connection.getOutputStream()) {
                output.write(
                        request.toString().getBytes(StandardCharsets.UTF_8)
                );
            }

            int statusCode = connection.getResponseCode();

            InputStream input = statusCode >= 200 && statusCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            StringBuilder result = new StringBuilder();

            if (input != null) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(input, StandardCharsets.UTF_8))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        result.append(line);
                    }
                }
            }

            Log.e("PennyWiseAI", "Server Response: " + result);

            JSONObject response =
                    new JSONObject(result.toString());

            if (statusCode >= 200 && statusCode < 300) {

                String answer = response.optString(
                        "answer",
                        "No answer received."
                );

                mainHandler.post(() -> {
                    txtAIResponse.setText(answer);
                    btnSendQuestion.setEnabled(true);
                    etQuestion.setText("");
                });

            } else {
                showError(response.optString(
                        "error",
                        "Something went wrong."
                ));
            }

        } catch (Exception e) {

            Log.e("PennyWiseAI", "Backend Error", e);

            showError(
                    "Connection failed. Please check your internet and try again."
            );

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void showError(String message) {

        mainHandler.post(() -> {
            txtAIResponse.setText(message);
            btnSendQuestion.setEnabled(true);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
