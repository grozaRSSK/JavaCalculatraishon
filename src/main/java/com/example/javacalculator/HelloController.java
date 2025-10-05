package com.example.javacalculator;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.MenuItem;
import java.util.Stack;

public class HelloController {
    @FXML
    private TextField Zadacha;
    @FXML
    private TextField Otvet;

    private StringBuilder expressionBuilder = new StringBuilder();
    private boolean wasEqualsPressed = false;
    private boolean expectingExponent = false;

    @FXML
    public void initialize() {
        // Инициализация без музыки
    }

    @FXML
    protected void ClickOnAction(javafx.event.ActionEvent actionEvent) {
        Button target = (Button) actionEvent.getTarget();
        String buttonText = target.getText();

        // Простой звуковой фидбек через beep (работает без дополнительных зависимостей)
        java.awt.Toolkit.getDefaultToolkit().beep();

        if (wasEqualsPressed && !buttonText.equals("=") && !buttonText.equals("C")) {
            expressionBuilder.setLength(0);
            Zadacha.setText("");
            wasEqualsPressed = false;
        }

        switch (buttonText) {
            case "=":
                calculateExpression();
                break;

            case "C":
                expressionBuilder.setLength(0);
                Zadacha.setText("");
                Otvet.setText("");
                wasEqualsPressed = false;
                expectingExponent = false;
                break;

            case "√":
                expressionBuilder.append("√");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case "SIN":
                expressionBuilder.append("sin(");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case "π":
                expressionBuilder.append("π");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case "x^y":
                expressionBuilder.append("^");
                Zadacha.setText(expressionBuilder.toString());
                expectingExponent = true;
                break;

            case "x²":
                if (expressionBuilder.length() > 0) {
                    expressionBuilder.append("^2");
                    Zadacha.setText(expressionBuilder.toString());
                }
                break;

            case "x³":
                if (expressionBuilder.length() > 0) {
                    expressionBuilder.append("^3");
                    Zadacha.setText(expressionBuilder.toString());
                }
                break;

            case "(":
                expressionBuilder.append("(");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case ")":
                expressionBuilder.append(")");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case ",":
                expressionBuilder.append(".");
                Zadacha.setText(expressionBuilder.toString());
                break;

            default:
                expressionBuilder.append(buttonText);
                Zadacha.setText(expressionBuilder.toString());
                break;
        }
    }

    @FXML
    protected void ClickOnNumber(javafx.event.ActionEvent actionEvent) {
        Button target = (Button) actionEvent.getTarget();
        String number = target.getText();

        // Звуковой фидбек
        java.awt.Toolkit.getDefaultToolkit().beep();

        if (wasEqualsPressed) {
            expressionBuilder.setLength(0);
            Zadacha.setText("");
            wasEqualsPressed = false;
            expectingExponent = false;
        }

        expressionBuilder.append(number);
        Zadacha.setText(expressionBuilder.toString());

        if (expectingExponent && Character.isDigit(number.charAt(0))) {
            expectingExponent = false;
        }
    }

    private void calculateExpression() {
        // Особый звук для вычисления (более длинный beep)
        new Thread(() -> {
            java.awt.Toolkit.getDefaultToolkit().beep();
            try { Thread.sleep(100); } catch (InterruptedException e) {}
            java.awt.Toolkit.getDefaultToolkit().beep();
        }).start();

        try {
            String expression = expressionBuilder.toString();

            if (expression.isEmpty()) {
                showError("Введите выражение!");
                return;
            }

            if (!areParenthesesBalanced(expression)) {
                showError("Несбалансированные скобки! Проверьте ( и )");
                return;
            }

            if (hasInvalidParentheses(expression)) {
                showError("Перед скобкой должен быть оператор (+, -, *, /)!\nПример: 2*(3+4) вместо 2(3+4)");
                return;
            }

            if (hasInvalidExponent(expression)) {
                showError("Некорректное использование степени!\nПример: 2^3 или (2+3)^(4*5)");
                return;
            }

            double result = evaluateExpression(expression);
            if (result == (long) result) {
                Otvet.setText(String.format("%d", (long) result));
            } else {
                Otvet.setText(String.format("%.6f", result).replaceAll("0*$", "").replaceAll("\\.$", ""));
            }
            wasEqualsPressed = true;
            expectingExponent = false;

        } catch (Exception e) {
            showError("Ошибка в выражении: " + e.getMessage());
        }
    }

    @FXML
    protected void ClickOnMenu(javafx.event.ActionEvent actionEvent) {
        MenuItem target = (MenuItem) actionEvent.getTarget();

        // Звуковой фидбек для меню
        java.awt.Toolkit.getDefaultToolkit().beep();

        switch (target.getText()) {
            case "Close":
                System.exit(0);
                break;

            case "Delete":
                expressionBuilder.setLength(0);
                Zadacha.setText("");
                Otvet.setText("");
                wasEqualsPressed = false;
                expectingExponent = false;
                break;

            case "Info":
                aboutMe("Меня зовут ГрозаПереломов и ПрезидентШансона и это моя самая лучшая программа\nкоторая рассчитывает всякую ерунду\n\nЗвуки: включены (системный beep)");
                break;

            case "Test Sound":
                // Тестовый звук
                new Thread(() -> {
                    for (int i = 0; i < 3; i++) {
                        java.awt.Toolkit.getDefaultToolkit().beep();
                        try { Thread.sleep(200); } catch (InterruptedException e) {}
                    }
                }).start();
                showInfo("Тестовый звук воспроизведен!");
                break;
        }
    }

    // Остальные методы остаются без изменений
    private boolean hasInvalidExponent(String expression) {
        expression = expression.replaceAll("\\s+", "");

        for (int i = 0; i < expression.length(); i++) {
            if (expression.charAt(i) == '^') {
                if (i == 0 || i == expression.length() - 1) {
                    return true;
                }

                char before = expression.charAt(i - 1);
                char after = expression.charAt(i + 1);

                if (!Character.isDigit(before) && before != ')' && before != 'π') {
                    return true;
                }

                if (!Character.isDigit(after) && after != '(' && after != '-' && after != 'π') {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean areParenthesesBalanced(String expression) {
        int balance = 0;
        for (char c : expression.toCharArray()) {
            if (c == '(') balance++;
            if (c == ')') balance--;
            if (balance < 0) return false;
        }
        return balance == 0;
    }

    private boolean hasInvalidParentheses(String expression) {
        expression = expression.replaceAll("\\s+", "");

        for (int i = 0; i < expression.length() - 1; i++) {
            char currentChar = expression.charAt(i);
            char nextChar = expression.charAt(i + 1);

            if (Character.isDigit(currentChar) && nextChar == '(') {
                return true;
            }

            if (currentChar == '.' && nextChar == '(') {
                return true;
            }

            if (currentChar == ')' && nextChar == '(') {
                return true;
            }

            if (currentChar == 'π' && nextChar == '(') {
                return true;
            }
        }

        return false;
    }

    private double evaluateExpression(String expression) {
        expression = expression.replaceAll("\\s+", "");
        Stack<Double> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                StringBuilder numBuilder = new StringBuilder();
                while (i < expression.length() &&
                        (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    numBuilder.append(expression.charAt(i++));
                }
                i--;
                numbers.push(Double.parseDouble(numBuilder.toString()));
            }
            else if (c == 'π') {
                numbers.push(Math.PI);
            }
            else if (c == '(') {
                operators.push(c);
            }
            else if (c == ')') {
                while (!operators.isEmpty() && operators.peek() != '(') {
                    numbers.push(applyOperation(operators.pop(), numbers.pop(), numbers.pop()));
                }
                if (!operators.isEmpty() && operators.peek() == '(') {
                    operators.pop();
                }
            }
            else if (c == '√') {
                i++;
                if (i < expression.length() && expression.charAt(i) == '(') {
                    i++;
                    StringBuilder numBuilder = new StringBuilder();
                    int parenthesesCount = 1;

                    while (i < expression.length() && parenthesesCount > 0) {
                        if (expression.charAt(i) == '(') parenthesesCount++;
                        else if (expression.charAt(i) == ')') parenthesesCount--;

                        if (parenthesesCount > 0) {
                            numBuilder.append(expression.charAt(i));
                        }
                        i++;
                    }
                    i--;

                    double number = evaluateExpression(numBuilder.toString());
                    numbers.push(Math.sqrt(number));
                } else {
                    StringBuilder numBuilder = new StringBuilder();
                    while (i < expression.length() &&
                            (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                        numBuilder.append(expression.charAt(i++));
                    }
                    i--;

                    double number = Double.parseDouble(numBuilder.toString());
                    numbers.push(Math.sqrt(number));
                }
            }
            else if (isOperator(c)) {
                if (c == '-' && (i == 0 || expression.charAt(i-1) == '(' || isOperator(expression.charAt(i-1)))) {
                    numbers.push(0.0);
                }

                while (!operators.isEmpty() && getPriority(operators.peek()) >= getPriority(c)) {
                    numbers.push(applyOperation(operators.pop(), numbers.pop(), numbers.pop()));
                }
                operators.push(c);
            }
            else if (i + 3 < expression.length() && expression.startsWith("sin(", i)) {
                i += 3;

                StringBuilder argBuilder = new StringBuilder();
                i++;
                int parenthesesCount = 1;

                while (i < expression.length() && parenthesesCount > 0) {
                    if (expression.charAt(i) == '(') parenthesesCount++;
                    else if (expression.charAt(i) == ')') parenthesesCount--;

                    if (parenthesesCount > 0) {
                        argBuilder.append(expression.charAt(i));
                    }
                    i++;
                }
                i--;

                double argument = evaluateExpression(argBuilder.toString());
                numbers.push(Math.sin(Math.toRadians(argument)));
            }
        }

        while (!operators.isEmpty()) {
            if (operators.peek() == '(') {
                operators.pop();
                continue;
            }
            numbers.push(applyOperation(operators.pop(), numbers.pop(), numbers.pop()));
        }

        return numbers.isEmpty() ? 0 : numbers.pop();
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '^';
    }

    private int getPriority(char operator) {
        switch (operator) {
            case '+': case '-': return 1;
            case '*': case '/': return 2;
            case '^': return 3;
            default: return 0;
        }
    }

    private double applyOperation(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new ArithmeticException("Деление на ноль");
                return a / b;
            case '^': return Math.pow(a, b);
            default: throw new IllegalArgumentException("Неизвестный оператор: " + op);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void aboutMe(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Обо мне");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}