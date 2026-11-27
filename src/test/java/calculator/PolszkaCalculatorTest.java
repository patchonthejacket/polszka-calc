package calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PolszkaCalculatorTest {

    private static final double DELTA = 1e-9;
    private PolszkaCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PolszkaCalculator();
    }

    @Test
    @DisplayName("Базовые арифметические операции: +, -, *, /")
    void testBasicOperations() {
        assertEquals(8.0, calculator.evaluate("3 + 4"), DELTA);
        assertEquals(6.0, calculator.evaluate("10 - 4"), DELTA);
        assertEquals(15.0, calculator.evaluate("3 * 5"), DELTA);
        assertEquals(2.5, calculator.evaluate("5 / 2"), DELTA);
    }

    @Test
    @DisplayName("Приоритет операторов и скобки")
    void testPrecedenceAndParentheses() {
        assertEquals(14.0, calculator.evaluate("2 + 3 * 4"), DELTA);
        assertEquals(20.0, calculator.evaluate("(2 + 3) * 4"), DELTA);
        assertEquals(3.0, calculator.evaluate("10 - 4 - 3"), DELTA);
        assertEquals(4.0, calculator.evaluate("24 / 3 / 2"), DELTA);
    }

    @Test
    @DisplayName("Возведение в степень: положительная, нулевая, отрицательная и правоассоциативность")
    void testExponentiation() {
        assertEquals(8.0, calculator.evaluate("2 ^ 3"), DELTA);
        assertEquals(1.0, calculator.evaluate("5 ^ 0"), DELTA);
        assertEquals(0.25, calculator.evaluate("2 ^ -2"), DELTA);
        assertEquals(512.0, calculator.evaluate("2 ^ 3 ^ 2"), DELTA);
    }

    @Test
    @DisplayName("Унарный минус в различных контекстах")
    void testUnaryMinus() {
        assertEquals(-5.0, calculator.evaluate("-5"), DELTA);
        assertEquals(5.0, calculator.evaluate("--5"), DELTA);
        assertEquals(-2.0, calculator.evaluate("-5 + 3"), DELTA);
        assertEquals(-6.0, calculator.evaluate("2 * (-3)"), DELTA);
        assertEquals(-6.0, calculator.evaluate("2 * -3"), DELTA);
        assertEquals(6.0, calculator.evaluate("3 - -3"), DELTA);
        assertEquals(1.0, calculator.evaluate("4 + -3"), DELTA);
        assertEquals(-2.0, calculator.evaluate("6 / -3"), DELTA);
        assertEquals(4.0, calculator.evaluate("-2 ^ 2"), DELTA);
    }

    @Test
    @DisplayName("Дробные числа и запись без целой части")
    void testDecimalNumbers() {
        assertEquals(4.25, calculator.evaluate("1.5 + 2.75"), DELTA);
        assertEquals(1.0, calculator.evaluate(".5 + .5"), DELTA);
    }

    @Test
    @DisplayName("Проверка корректности формирования ОПЗ для выражения")
    void testToRpnConversion() {
        List<String> tokens = calculator.tokenize("3 + 4 * 2 / (1 - 5) ^ 2");
        List<String> rpn = calculator.toRpn(tokens);
        assertEquals(
                List.of("3", "4", "2", "*", "1", "5", "-", "2", "^", "/", "+"),
                rpn
        );
        assertEquals(3.5, calculator.evaluate("3 + 4 * 2 / (1 - 5) ^ 2"), DELTA);
    }

    @Test
    @DisplayName("Исключения при пустом или null-выражении")
    void testEmptyOrNullExpression() {
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate(null));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate(""));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("   \t\n "));
    }

    @Test
    @DisplayName("Исключения при неизвестных символах")
    void testInvalidTokens() {
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("1.2.3 + 4"));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate(". + 2"));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("2 & 3"));
    }

    @Test
    @DisplayName("Исключения при несогласованных скобках")
    void testMismatchedParentheses() {
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("(2 + 3"));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("2 + 3)"));
    }

    @Test
    @DisplayName("Исключения при неправильном количетстве операндов")
    void testMalformedExpressions() {
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("-"));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("5 +"));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("* 5"));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("5 (6)"));
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate("()"));
    }

    @Test
    @DisplayName("Арифметические исключения: деление на ноль и 0 в отрицательной степени")
    void testArithmeticExceptions() {
        assertThrows(ArithmeticException.class, () -> calculator.evaluate("10 / 0"));
        assertThrows(ArithmeticException.class, () -> calculator.evaluate("5 / (2 - 2)"));
        assertThrows(ArithmeticException.class, () -> calculator.evaluate("0 ^ -1"));
    }
}