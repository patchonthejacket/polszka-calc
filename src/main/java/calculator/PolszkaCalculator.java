package calculator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Калькулятор выражений на основе обратной польской записи (ОПЗ).
 */
public final class PolszkaCalculator {

    /** Приоритет сложения и вычитания. */
    private static final int PREC_ADD_SUB = 1;

    /** Приоритет умножения и деления. */
    private static final int PREC_MUL_DIV = 2;

    /** Приоритет возведения в степень. */
    private static final int PREC_POW = 3;

    /** Приоритет унарного минуса. */
    private static final int PREC_UNARY = 4;

    /**
     * Вычисляет значение математического выражения.
     *
     * @param expression строка с выражением
     * @return результат вычисления
     */
    public double evaluate(final String expression) {
        return evaluate(expression, new ArrayList<>());
    }

    /**
     * Вычисляет выражение и сохраняет пошаговый ход решения.
     *
     * @param expression строка с выражением
     * @param steps список для записи шагов вычисления
     * @return результат вычисления
     */
    public double evaluate(
            final String expression,
            final List<String> steps) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Выражение не может быть пустым");
        }
        steps.add("Входное выражение: " + expression);
        List<String> tokens = tokenize(expression);
        steps.add("Токены: " + tokens);
        List<String> rpn = toRpn(tokens);
        steps.add("ОПЗ: " + String.join(" ", rpn));
        double result = calculateRpn(rpn, steps);
        steps.add("Ответ: " + result);
        return result;
    }

    /**
     * Переводит список токенов из инфиксной нотации в ОПЗ.
     *
     * @param tokens список токенов инфиксного выражения
     * @return список токенов в ОПЗ
     */
    public List<String> toRpn(final List<String> tokens) {
        List<String> output = new ArrayList<>();
        Deque<String> stack = new ArrayDeque<>();

        for (String token : tokens) {
            if (isNumber(token)) {
                output.add(token);
            } else if ("(".equals(token)) {
                stack.push(token);
            } else if (")".equals(token)) {
                while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                    output.add(stack.pop());
                }
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Несогласованные скобки");
                }
                stack.pop();
            } else {
                while (!stack.isEmpty()
                        && !"(".equals(stack.peek())
                        && shouldPop(token, stack.peek())) {
                    output.add(stack.pop());
                }
                stack.push(token);
            }
        }

        while (!stack.isEmpty()) {
            String top = stack.pop();
            if ("(".equals(top)) {
                throw new IllegalArgumentException(
                        "Несогласованные скобки");
            }
            output.add(top);
        }

        return output;
    }

    /**
     * Разбивает входную строку на отдельные токены.
     *
     * @param expression исходная строка
     * @return список токенов
     */
    public List<String> tokenize(final String expression) {
        List<String> tokens = new ArrayList<>();
        int i = 0;

        while (i < expression.length()) {
            char ch = expression.charAt(i);

            if (Character.isWhitespace(ch)) {
                i++;
                continue;
            }

            if (isDigitOrDot(ch)) {
                StringBuilder number = new StringBuilder();
                int dotCount = 0;

                while (i < expression.length()
                        && isDigitOrDot(expression.charAt(i))) {
                    char current = expression.charAt(i);
                    if (current == '.') {
                        dotCount++;
                    }
                    number.append(current);
                    i++;
                }

                String numStr = number.toString();
                if (dotCount > 1 || ".".equals(numStr)) {
                    throw new IllegalArgumentException(
                            "Некорректное число: " + numStr);
                }
                tokens.add(numStr);
                continue;
            }

            if (ch == '-') {
                if (tokens.isEmpty()
                        || isUnaryContext(
                        tokens.get(tokens.size() - 1))) {
                    tokens.add("~");
                } else {
                    tokens.add("-");
                }
            } else if (isSupportedSymbol(ch)) {
                tokens.add(String.valueOf(ch));
            } else {
                throw new IllegalArgumentException(
                        "Недопустимый символ: " + ch);
            }
            i++;
        }

        return tokens;
    }

    private double calculateRpn(
            final List<String> rpnTokens,
            final List<String> steps) {
        Deque<Double> stack = new ArrayDeque<>();

        for (String token : rpnTokens) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
                steps.add("Число в стек: " + token
                        + " -> стек: " + stack);
            } else if ("~".equals(token)) {
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Нет операнда для унарного минуса");
                }
                double val = -stack.pop();
                stack.push(val);
                steps.add("Унарный минус: " + val
                        + " -> стек: " + stack);
            } else {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException(
                            "Мало операндов для: " + token);
                }
                double right = stack.pop();
                double left = stack.pop();
                double res = applyBinaryOperator(token, left, right);
                stack.push(res);
                steps.add("Вычисление: " + left + " " + token + " "
                        + right + " = " + res + " -> стек: " + stack);
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException(
                    "Некорректная структура выражения");
        }

        return stack.pop();
    }

    private double applyBinaryOperator(
            final String operator,
            final double left,
            final double right) {
        if ("+".equals(operator)) {
            return left + right;
        } else if ("-".equals(operator)) {
            return left - right;
        } else if ("*".equals(operator)) {
            return left * right;
        } else if ("/".equals(operator)) {
            if (right == 0.0) {
                throw new ArithmeticException("Деление на ноль");
            }
            return left / right;
        } else {
            return power(left, (int) right);
        }
    }

    private double power(final double base, final int exponent) {
        if (exponent < 0) {
            if (base == 0.0) {
                throw new ArithmeticException(
                        "Возведение нуля в отрицательную степень");
            }
            return 1.0 / power(base, -exponent);
        }
        double result = 1.0;
        for (int i = 0; i < exponent; i++) {
            result *= base;
        }
        return result;
    }

    private boolean shouldPop(
            final String currentOp,
            final String stackOp) {
        int currentPrecedence = getPrecedence(currentOp);
        int stackPrecedence = getPrecedence(stackOp);

        if (isRightAssociative(currentOp)) {
            return stackPrecedence > currentPrecedence;
        }
        return stackPrecedence >= currentPrecedence;
    }

    private int getPrecedence(final String operator) {
        if ("+".equals(operator) || "-".equals(operator)) {
            return PREC_ADD_SUB;
        }
        if ("*".equals(operator) || "/".equals(operator)) {
            return PREC_MUL_DIV;
        }
        if ("^".equals(operator)) {
            return PREC_POW;
        }
        return PREC_UNARY;
    }

    private boolean isRightAssociative(final String operator) {
        return "^".equals(operator) || "~".equals(operator);
    }

    private boolean isUnaryContext(final String previousToken) {
        return "(".equals(previousToken) || isOperator(previousToken);
    }

    private boolean isOperator(final String token) {
        return "+".equals(token)
                || "-".equals(token)
                || "*".equals(token)
                || "/".equals(token)
                || "^".equals(token)
                || "~".equals(token);
    }

    private boolean isSupportedSymbol(final char ch) {
        return ch == '('
                || ch == ')'
                || ch == '+'
                || ch == '*'
                || ch == '/'
                || ch == '^';
    }

    private boolean isDigitOrDot(final char ch) {
        return Character.isDigit(ch) || ch == '.';
    }

    public double negate(final double value) {
        return -value;
    }
    
    private boolean isNumber(final String token) {
        return isDigitOrDot(token.charAt(0));
    }
}
