package com.guild.cli.command;

import com.guild.cli.InputHelper;
import com.guild.core.model.Guild;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestRank;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class CreateQuestCommand implements Command {
    private final GuildService service;

    public CreateQuestCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Разместить новый квест на доске";
    }

    @Override
    public void execute(Scanner scanner) {
        List<Guild> guilds = service.getAllGuilds();
        if (guilds.isEmpty()) {
            System.out.println("Нет ни одного филиала гильдии.");
            return;
        }

        String title = InputHelper.readNonEmptyString(scanner, "Название задания");
        QuestRank rank = InputHelper.readEnum(
                scanner,
                "Ранг сложности",
                QuestRank.class,
                r -> String.format("%s (мин. уровень %d, +%d опыта)", r.name(), r.getMinRequiredLevel(), r.getExperienceReward())
        );
        int reward = InputHelper.readInt(scanner, "Награда золотом (>= 1)", 1);

        com.guild.cli.ConsolePrinter.printGuildsTable(guilds);
        Long guildId = InputHelper.readLong(scanner, "ID филиала гильдии");

        Quest created = service.createQuest(title, rank, reward, guildId);
        System.out.println("Квест добавлен: " + created);
    }
}
