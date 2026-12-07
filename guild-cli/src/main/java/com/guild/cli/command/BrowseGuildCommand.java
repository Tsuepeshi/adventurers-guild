package com.guild.cli.command;

import com.guild.cli.ConsolePrinter;
import com.guild.cli.InputHelper;
import com.guild.core.model.Hero;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestStatus;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class BrowseGuildCommand implements Command {
    private final GuildService service;

    public BrowseGuildCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Просмотр: доска квестов, реестр авантюристов и отчёты (подменю)";
    }

    @Override
    public void execute(Scanner scanner) {
        while (true) {
            ConsolePrinter.printHeader("ПРОСМОТР ДАННЫХ ГИЛЬДИИ");
            System.out.println("  1. Доска квестов");
            System.out.println("  2. Реестр авантюристов");
            System.out.println("  3. Досье конкретного авантюриста");
            System.out.println("  4. Контракты (активные / все)");
            System.out.println("  5. Филиалы, навыки и трофеи");
            System.out.println("  6. Полная сводка гильдии");
            System.out.println("  0. Назад в главное меню");
            System.out.print("Выберите раздел: ");

            if (!scanner.hasNextLine()) {
                return;
            }
            String choice = scanner.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1" -> showQuestBoardSubmenu(scanner);
                case "2" -> ConsolePrinter.printHeroesTable(service.getAllHeroes(), service);
                case "3" -> showHeroDossier(scanner);
                case "4" -> showContractsSubmenu(scanner);
                case "5" -> {
                    ConsolePrinter.printGuildsTable(service.getAllGuilds());
                    System.out.println();
                    ConsolePrinter.printSkillsTable(service.getAllSkills());
                    System.out.println();
                    ConsolePrinter.printTrophiesTable(service.getAllTrophies(), service);
                }
                case "6" -> new ListAllCommand(service).execute(scanner);
                case "0", "назад", "back" -> {
                    return;
                }
                default -> System.out.println("Неизвестный раздел. Введите цифру от 0 до 6.");
            }
        }
    }

    private void showQuestBoardSubmenu(Scanner scanner) {
        System.out.println(" --- ФИЛЬТР ДОСКИ КВЕСТОВ ---");
        System.out.println("  1. Все квесты");
        System.out.println("  2. Только открытые (OPEN)");
        System.out.println("  3. В работе (IN_PROGRESS)");
        System.out.println("  4. Завершённые (COMPLETED)");
        System.out.println("  0. Назад");
        System.out.print("Выберите фильтр: ");

        if (!scanner.hasNextLine()) {
            return;
        }
        String filter = scanner.nextLine().trim();
        switch (filter) {
            case "1" -> ConsolePrinter.printQuestsTable("ДОСКА КВЕСТОВ: ВСЕ", service.getAllQuests(), service);
            case "2" -> ConsolePrinter.printQuestsTable("ДОСКА КВЕСТОВ: ОТКРЫТЫЕ", filterQuests(QuestStatus.OPEN), service);
            case "3" -> ConsolePrinter.printQuestsTable("ДОСКА КВЕСТОВ: В РАБОТЕ", filterQuests(QuestStatus.IN_PROGRESS), service);
            case "4" -> ConsolePrinter.printQuestsTable("ДОСКА КВЕСТОВ: ЗАВЕРШЁННЫЕ", filterQuests(QuestStatus.COMPLETED), service);
            case "0" -> {}
            default -> System.out.println("Неизвестный фильтр.");
        }
    }

    private void showHeroDossier(Scanner scanner) {
        List<Hero> heroes = service.getAllHeroes();
        if (heroes.isEmpty()) {
            System.out.println("В гильдии пока нет зарегистрированных авантюристов.");
            return;
        }
        ConsolePrinter.printHeroesTable(heroes, service);
        Long heroId = InputHelper.readLong(scanner, "ID авантюриста для просмотра досье");
        Hero hero = heroes.stream()
                .filter(h -> h.getId().equals(heroId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Герой с ID " + heroId + " не найден."));
        ConsolePrinter.printHeroDossier(hero, service);
    }

    private void showContractsSubmenu(Scanner scanner) {
        System.out.println(" --- ПРОСМОТР КОНТРАКТОВ ---");
        System.out.println("  1. Только активные");
        System.out.println("  2. Все контракты");
        System.out.println("  0. Назад");
        System.out.print("Выберите вариант: ");

        if (!scanner.hasNextLine()) {
            return;
        }
        String filter = scanner.nextLine().trim();
        switch (filter) {
            case "1" -> ConsolePrinter.printContractsTable(
                    "АКТИВНЫЕ КОНТРАКТЫ",
                    service.getAllContracts().stream().filter(c -> !c.isCompleted()).toList(),
                    service
            );
            case "2" -> ConsolePrinter.printContractsTable("ВСЕ КОНТРАКТЫ", service.getAllContracts(), service);
            case "0" -> {}
            default -> System.out.println("Неизвестный вариант.");
        }
    }

    private List<Quest> filterQuests(QuestStatus status) {
        return service.getAllQuests().stream()
                .filter(q -> q.getStatus() == status)
                .toList();
    }
}
