package com.rma1.harissaric.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.rma1.harissaric.calculator.adapter.HistoryAdapter;
import com.rma1.harissaric.calculator.model.HistoryItem;
import com.rma1.harissaric.calculator.util.ExpressionEvaluator;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView textViewInput, textViewResult, textViewEmptyHistory;
    private ListView listViewHistory;
    private View historyPanel;
    private boolean isHistoryVisible = false;

    private StringBuilder input = new StringBuilder();
    private List<HistoryItem> historyList = new ArrayList<>();
    private HistoryAdapter historyAdapter;

    private boolean lastResultDisplayed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewInput = findViewById(R.id.textViewInput);
        textViewResult = findViewById(R.id.textViewResult);
        listViewHistory = findViewById(R.id.listViewHistory);
        textViewEmptyHistory = new TextView(this);
        textViewEmptyHistory.setText("No calculations yet!");
        textViewEmptyHistory.setTextSize(16f);
        textViewEmptyHistory.setPadding(32, 32, 32, 32);
        ((FrameLayout) findViewById(R.id.historyPanel)).addView(textViewEmptyHistory);
        listViewHistory.setEmptyView(textViewEmptyHistory);

        historyPanel = findViewById(R.id.historyPanel);
        ImageButton buttonToggleHistory = findViewById(R.id.buttonToggleHistory);

        // History adapter
        historyAdapter = new HistoryAdapter(this, historyList);
        listViewHistory.setAdapter(historyAdapter);

        // Toggle history panel
        buttonToggleHistory.setOnClickListener(v -> toggleHistory());

        // Setup calculator buttons
        GridLayout grid = findViewById(R.id.calculatorGrid);
        for (int i = 0; i < grid.getChildCount(); i++) {
            View child = grid.getChildAt(i);
            if (child instanceof Button) {
                child.setOnClickListener(this::onButtonClick);
            }
        }
    }

    private void toggleHistory() {
        isHistoryVisible = !isHistoryVisible;
        historyPanel.setVisibility(isHistoryVisible ? View.VISIBLE : View.GONE);
    }

    private void onButtonClick(View view) {
        Button button = (Button) view;
        String value = button.getText().toString();

        // Only clear for numeric buttons, not functions
        if (lastResultDisplayed && !value.equals("=") && !value.equals("DEL")
                && !value.equals("√") && !value.equals("x²")
                && !value.equals("sin") && !value.equals("cos")) {
            // Only clear for numeric/operator buttons
            input.setLength(0);
            textViewInput.setText("");
            textViewResult.setText("0");
            lastResultDisplayed = false;
        }

        switch (value) {
            case "DEL":
                if (input.length() > 0) {
                    input.deleteCharAt(input.length() - 1);
                }
                textViewResult.setText(input.length() > 0 ? input.toString() : "0");
                break;
            case "=":
                calculateResult();
                return;
            case "√":
                applyFunction("sqrt");
                return;
            case "x²":
                applyFunction("square");
                return;
            case "sin":
                applyFunction("sin");
                return;
            case "cos":
                applyFunction("cos");
                return;
            default:
                input.append(value);
                break;
        }

        textViewInput.setText(input.toString());
    }

    private void calculateResult() {
        try {
            String expression = input.toString();
            if (expression.isEmpty()) return;

            double result = evaluateExpression(expression);
            String resultStr = removeTrailingZero(result);

            textViewResult.setText(resultStr);
            addToHistory(expression, resultStr);

            lastResultDisplayed = true;

        } catch (Exception e) {
            textViewResult.setText("Error");
        }
    }

    private void applyFunction(String function) {
        try {
            String currentExpression = input.length() > 0 ? input.toString() : textViewResult.getText().toString();
            double value = evaluateExpression(currentExpression);
            double result = 0;
            String displayExpression = "";

            switch (function) {
                case "sqrt":
                    result = Math.sqrt(value);
                    displayExpression = "√(" + currentExpression + ")";
                    break;
                case "square":
                    result = value * value;
                    displayExpression = "(" + currentExpression + ")²";
                    break;
                case "sin":
                    result = Math.sin(Math.toRadians(value));
                    displayExpression = "sin(" + currentExpression + ")";
                    break;
                case "cos":
                    result = Math.cos(Math.toRadians(value));
                    displayExpression = "cos(" + currentExpression + ")";
                    break;
            }

            // Update input and result
            textViewInput.setText(displayExpression);
            textViewResult.setText(removeTrailingZero(result));
            addToHistory(displayExpression, removeTrailingZero(result));

            input.setLength(0); // Clear input so user can continue typing
            lastResultDisplayed = true;

        } catch (Exception e) {
            textViewResult.setText("Error");
        }
    }

    private void addToHistory(String operation, String result) {
        historyList.add(0, new HistoryItem(operation, result));
        historyAdapter.notifyDataSetChanged();
    }

    private double evaluateExpression(String expression) {
        expression = expression.replace("×", "*").replace("÷", "/");
        return new ExpressionEvaluator().evaluate(expression);
    }

    private String removeTrailingZero(double number) {
        if (number == (long) number)
            return String.format("%d", (long) number);
        else
            return String.format("%s", number);
    }
}
