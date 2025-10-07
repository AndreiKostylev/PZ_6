package com.example.tr;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private EditText inputField;
    private String currentInput = "";
    private boolean hasResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputField = findViewById(R.id.inputField);
        setupButtonListeners();
    }

    private void setupButtonListeners() {
        int[] numberButtons = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};

        for (int id : numberButtons) {
            findViewById(id).setOnClickListener(v -> appendNumber(((Button) v).getText().toString()));
        }

        findViewById(R.id.btnPlus).setOnClickListener(v -> appendOperator("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> appendOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> appendOperator("*"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> appendOperator("/"));
        findViewById(R.id.btnDot).setOnClickListener(v -> appendDecimalPoint());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearInput());
        findViewById(R.id.btnBackspace).setOnClickListener(v -> backspace());
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculateResult());

        // Новые кнопки
        findViewById(R.id.btnPower).setOnClickListener(v -> calculatePower());
        findViewById(R.id.btnSqrt).setOnClickListener(v -> calculateSquareRoot());
    }

    private void appendNumber(String number) {
        if (hasResult) {
            currentInput = "";
            hasResult = false;
        }
        currentInput += number;
        updateDisplay();
    }

    private void appendOperator(String operator) {
        if (currentInput.isEmpty()) return;

        char lastChar = currentInput.charAt(currentInput.length() - 1);
        if (isOperator(lastChar)) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
        }
        currentInput += operator;
        updateDisplay();
        hasResult = false;
    }

    private void appendDecimalPoint() {
        if (hasResult) {
            currentInput = "";
            hasResult = false;
        }
        if (currentInput.isEmpty() || isOperator(currentInput.charAt(currentInput.length() - 1))) {
            currentInput += "0.";
        } else if (!hasDecimalPoint(currentInput)) {
            currentInput += ".";
        }
        updateDisplay();
    }

    private void calculateResult() {
        if (currentInput.isEmpty()) return;

        try {
            String expression = currentInput.replace("×", "*").replace("÷", "/");

            if (expression.contains("/0")) {
                inputField.setText("Ошибка: деление на ноль");
                currentInput = "";
                return;
            }

            double result = eval(expression);
            if (Double.isInfinite(result) || Double.isNaN(result)) {
                inputField.setText("Ошибка вычисления");
                currentInput = "";
            } else {
                currentInput = formatResult(result);
                updateDisplay();
                hasResult = true;
            }
        } catch (Exception e) {
            inputField.setText("Ошибка в выражении");
            currentInput = "";
        }
    }


    private void calculatePower() {
        if (currentInput.isEmpty()) return;

        try {
            double number = Double.parseDouble(currentInput);
            double result = number * number; // x²
            currentInput = formatResult(result);
            updateDisplay();
            hasResult = true;
        } catch (NumberFormatException e) {
            inputField.setText("Ошибка: не число");
            currentInput = "";
        }
    }

    private void calculateSquareRoot() {
        if (currentInput.isEmpty()) return;

        try {
            double number = Double.parseDouble(currentInput);
            if (number < 0) {
                inputField.setText("Ошибка: корень из отриц.");
                currentInput = "";
                return;
            }
            double result = Math.sqrt(number);
            currentInput = formatResult(result);
            updateDisplay();
            hasResult = true;
        } catch (NumberFormatException e) {
            inputField.setText("Ошибка: не число");
            currentInput = "";
        }
    }


    private String formatResult(double result) {
        if (result == (long) result) {
            return String.valueOf((long) result);
        } else {

            return String.format("%.10f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
        }
    }


    private boolean hasDecimalPoint(String str) {

        for (int i = str.length() - 1; i >= 0; i--) {
            char c = str.charAt(i);
            if (c == '.') return true;
            if (isOperator(c)) break;
        }
        return false;
    }

    private double eval(String expression) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Непредвиденный символ: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (; ; ) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (; ; ) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Непредвиденный символ: " + (char) ch);
                }

                return x;
            }
        }.parse();
    }

    private void clearInput() {
        currentInput = "";
        updateDisplay();
        hasResult = false;
    }

    private void backspace() {
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            updateDisplay();
        }
        hasResult = false;
    }

    private void updateDisplay() {
        inputField.setText(currentInput);
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }
}