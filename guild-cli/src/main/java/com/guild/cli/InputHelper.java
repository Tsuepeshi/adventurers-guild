package com.guild.cli;

import java.util.Scanner;
import java.util.function.Function;

public final class InputHelper {
    private InputHelper() {}

    public static class CommandCancelledException extends RuntimeException {
        public CommandCancelledException() {
            super("Операция отменена пользователем.");
        }
    }

    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (или 'отмена'): ");
            String line = nextLineOrCancel(scanner).trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Значение не может быть пустым. Попробуйте снова.");
        }
    }

    public static int readInt(Scanner scanner, String prompt, int min) {
        while (true) {
            System.out.print(prompt + " (или 'отмена'): ");
            String line = nextLineOrCancel(scanner).trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min) {
                    return value;
                }
                System.out.println("Число должно быть не меньше " + min + ".");
            } catch (NumberFormatException e) {
                System.out.println("Введите корректное целое число.");
            }
        }
    }

    public static Long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (или 'отмена'): ");
            String line = nextLineOrCancel(scanner).trim();
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите корректный числовой ID.");
            }
        }
    }

    public static <E extends Enum<E>> E readEnum(Scanner scanner, String prompt, Class<E> enumType) {
        return readEnum(scanner, prompt, enumType, Enum::name);
    }

    public static <E extends Enum<E>> E readEnum(Scanner scanner, String prompt, Class<E> enumType, Function<E, String> labelFormatter) {
        E[] values = enumType.getEnumConstants();
        while (true) {
            System.out.println(prompt + ":");
            for (int i = 0; i < values.length; i++) {
                System.out.printf("  %d. %s%n", i + 1, labelFormatter.apply(values[i]));
            }
            System.out.print("Выберите номер или название (или 'отмена'): ");
            String raw = nextLineOrCancel(scanner).trim();

            try {
                int index = Integer.parseInt(raw);
                if (index >= 1 && index <= values.length) {
                    return values[index - 1];
                }
            } catch (NumberFormatException ignored) {
                try {
                    return Enum.valueOf(enumType, raw.toUpperCase());
                } catch (IllegalArgumentException ignored2) {
                    // Повторим запрос ниже
                }
            }
            System.out.println("Некорректный выбор. Укажите номер из списка или точное название.");
        }
    }

    public static boolean readConfirmation(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String answer = nextLineOrCancel(scanner).trim().toLowerCase();
            if ("y".equals(answer) || "yes".equals(answer) || "д".equals(answer) || "да".equals(answer)) {
                return true;
            }
            if ("n".equals(answer) || "no".equals(answer) || "н".equals(answer) || "нет".equals(answer)) {
                return false;
            }
            System.out.println("Введите 'y' (да) или 'n' (нет).");
        }
    }

    private static String nextLineOrCancel(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            throw new CommandCancelledException();
        }
        String line = scanner.nextLine();
        String trimmed = line.trim();
        if ("отмена".equalsIgnoreCase(trimmed) || "cancel".equalsIgnoreCase(trimmed)) {
            throw new CommandCancelledException();
        }
        return line;
    }
}
