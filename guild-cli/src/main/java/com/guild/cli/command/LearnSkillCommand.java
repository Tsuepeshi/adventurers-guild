package com.guild.cli.command;

import com.guild.cli.InputHelper;
import com.guild.core.model.Hero;
import com.guild.core.model.Skill;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class LearnSkillCommand implements Command {
    private final GuildService service;

    public LearnSkillCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Обучить героя навыку";
    }

    @Override
    public void execute(Scanner scanner) {
        List<Hero> heroes = service.getAllHeroes();
        List<Skill> skills = service.getAllSkills();
        if (heroes.isEmpty() || skills.isEmpty()) {
            System.out.println("Для обучения нужны хотя бы один герой и один навык.");
            return;
        }

        com.guild.cli.ConsolePrinter.printHeroesTable(heroes, service);
        Long heroId = InputHelper.readLong(scanner, "ID героя");

        com.guild.cli.ConsolePrinter.printSkillsTable(skills);
        Long skillId = InputHelper.readLong(scanner, "ID навыка");

        service.learnSkill(heroId, skillId);
        System.out.println("Навык успешно изучен героем!");
    }
}
