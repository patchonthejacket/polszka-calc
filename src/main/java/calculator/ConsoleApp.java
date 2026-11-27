package calculator;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Консольное приложение калькулятора на основе ОПЗ.
 */
public final class ConsoleApp {

    private ConsoleApp() {
    }

    /**
     * Точка входа консольного приложения.
     *
     * @param args аргументы командной строки
     */
    public static void main(final String[] args) {
        PolszkaCalculator calculator = new PolszkaCalculator();
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("--------------------------------------------------------------------------------POLSZKA CALCULATOR !!!--------------------------------------------------------------------------------");
        System.out.println(" Введите выражение (exit - выход)");

        while (true) {
            System.out.print("\nВведите выражение > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(input)) {
                System.out.println("Выход из программы.");
                break;
            }

            List<String> steps = new ArrayList<>();
            try {
                calculator.evaluate(input, steps);
                for (String step : steps) {
                    System.out.println(step);
                }
            } catch (final IllegalArgumentException
                           | ArithmeticException ex) {
                for (String step : steps) {
                    System.out.println(step);
                }
                System.out.println("[ОШИБКА]: " + ex.getMessage());
            }
        }
    }
}
