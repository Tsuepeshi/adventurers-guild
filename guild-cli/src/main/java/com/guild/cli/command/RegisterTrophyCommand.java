package com.guild.cli.command;

import com.guild.cli.InputHelper;
import com.guild.core.model.Hero;
import com.guild.core.model.Trophy;
import com.guild.core.model.TrophyRarity;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class RegisterTrophyCommand implements Command {
    private final GuildService service;

    public RegisterTrophyCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Зарегистрировать добытый героем трофей/артефакт";
    }

    @Override
    public void execute(Scanner scanner) {
        List<Hero> heroes = service.getAllHeroes();
        if (heroes.isEmpty()) {
            System.out.println("Сначала зарегистрируйте хотя бы одного героя.");
            return;
        }

        String name = InputHelper.readNonEmptyString(scanner, "Название трофея");
        TrophyRarity rarity = InputHelper.readEnum(scanner, "Редкость трофея", TrophyRarity.class);
        int value = InputHelper.readInt(scanner, "Оценочная стоимость (>= 0)", 0);

        com.guild.cli.ConsolePrinter.printHeroesTable(heroes, service);
        Long heroId = InputHelper.readLong(scanner, "ID героя-владельца");

        Trophy trophy = service.registerTrophy(name, rarity, value, heroId);
        System.out.println("Трофей внесен в реестр: " + trophy);
    }
}
