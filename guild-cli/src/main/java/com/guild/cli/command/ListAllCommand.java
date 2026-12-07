package com.guild.cli.command;

import com.guild.core.service.GuildService;
import java.util.Scanner;

public class ListAllCommand implements Command {
    private final GuildService service;

    public ListAllCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Показать все записи гильдии";
    }

    @Override
    public void execute(Scanner scanner) {
        com.guild.cli.ConsolePrinter.printGuildsTable(service.getAllGuilds());
        System.out.println();
        com.guild.cli.ConsolePrinter.printSkillsTable(service.getAllSkills());
        System.out.println();
        com.guild.cli.ConsolePrinter.printHeroesTable(service.getAllHeroes(), service);
        System.out.println();
        com.guild.cli.ConsolePrinter.printQuestsTable("ДОСКА КВЕСТОВ", service.getAllQuests(), service);
        System.out.println();
        com.guild.cli.ConsolePrinter.printContractsTable("КОНТРАКТЫ", service.getAllContracts(), service);
        System.out.println();
        com.guild.cli.ConsolePrinter.printTrophiesTable(service.getAllTrophies(), service);
    }
}
