package com.guild.cli.command;

import com.guild.cli.InputHelper;
import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class RegisterHeroCommand implements Command {
    private final GuildService service;

    public RegisterHeroCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Зарегистрировать нового героя";
    }

    @Override
    public void execute(Scanner scanner) {
        List<Guild> guilds = service.getAllGuilds();
        if (guilds.isEmpty()) {
            System.out.println("Нет ни одного филиала гильдии.");
            return;
        }

        String name = InputHelper.readNonEmptyString(scanner, "Имя героя");
        HeroClass heroClass = InputHelper.readEnum(scanner, "Класс героя", HeroClass.class);
        int level = InputHelper.readInt(scanner, "Начальный уровень (>= 1)", 1);

        com.guild.cli.ConsolePrinter.printGuildsTable(guilds);
        Long guildId = InputHelper.readLong(scanner, "ID филиала гильдии");

        Hero created = service.registerHero(name, heroClass, level, guildId);
        System.out.println("Успешно зарегистрирован: " + created);
    }
}
