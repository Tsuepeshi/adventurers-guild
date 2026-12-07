package com.guild.cli;

import com.guild.cli.command.Command;
import com.guild.cli.command.CommandFactory;

import java.util.Scanner;

public class ConsoleApp {
    private final CommandFactory commandFactory;

    public ConsoleApp(CommandFactory commandFactory) {
        this.commandFactory = commandFactory;
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== ДОБРО ПОЖАЛОВАТЬ В ГИЛЬДИЮ ИСКАТЕЛЕЙ ПРИКЛЮЧЕНИЙ ===");

        while (true) {
            printMenu();
            System.out.print("Выберите действие: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();

            if ("0".equals(input) || "exit".equalsIgnoreCase(input) || "выход".equalsIgnoreCase(input)) {
                System.out.println("Гильдия закрывается. До встречи!");
                break;
            }

            commandFactory.getCommand(input).ifPresentOrElse(
                    cmd -> {
                        try {
                            cmd.execute(scanner);
                        } catch (InputHelper.CommandCancelledException e) {
                            System.out.println("[Отмена]: " + e.getMessage());
                        } catch (Exception e) {
                            System.out.println("[Ошибка]: " + e.getMessage());
                        }
                    },
                    () -> System.out.println("Неизвестная команда. Попробуйте снова.")
            );
            System.out.println();
        }
    }

    private void printMenu() {
        ConsolePrinter.printHeader("ГЛАВНОЕ МЕНЮ ГИЛЬДИИ");
        System.out.println("  [Авантюристы и навыки]");
        printCommandLine("1");
        printCommandLine("2");
        printCommandLine("3");
        System.out.println("  [Доска квестов и контракты]");
        printCommandLine("4");
        printCommandLine("5");
        printCommandLine("6");
        printCommandLine("7");
        System.out.println("  [Просмотр и отчёты]");
        printCommandLine("8");
        System.out.println("  ----------------------------------------------------------------------------");
        System.out.println("  0. Выход");
    }

    private void printCommandLine(String key) {
        commandFactory.getCommand(key).ifPresent(cmd ->
                System.out.printf("  %s. %s%n", key, cmd.getDescription()));
    }
}
