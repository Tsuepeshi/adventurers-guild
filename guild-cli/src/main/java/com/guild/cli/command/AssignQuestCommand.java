package com.guild.cli.command;

import com.guild.cli.InputHelper;
import com.guild.core.model.Contract;
import com.guild.core.model.Hero;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestStatus;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class AssignQuestCommand implements Command {
    private final GuildService service;

    public AssignQuestCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Подписать контракт (выдать квест герою)";
    }

    @Override
    public void execute(Scanner scanner) {
        List<Hero> heroes = service.getAllHeroes();
        if (heroes.isEmpty()) {
            System.out.println("Сначала зарегистрируйте хотя бы одного героя.");
            return;
        }

        List<Quest> openQuests = service.getAllQuests().stream()
                .filter(q -> q.getStatus() == QuestStatus.OPEN)
                .toList();
        if (openQuests.isEmpty()) {
            System.out.println("Сейчас нет открытых (OPEN) квестов.");
            return;
        }

        com.guild.cli.ConsolePrinter.printHeroesTable(heroes, service);
        Long heroId = InputHelper.readLong(scanner, "ID героя");

        com.guild.cli.ConsolePrinter.printQuestsTable("ОТКРЫТЫЕ КВЕСТЫ", openQuests, service);
        Long questId = InputHelper.readLong(scanner, "ID квеста");

        Contract contract = service.assignQuest(heroId, questId);
        System.out.println("Контракт подписан: " + contract);
    }
}
