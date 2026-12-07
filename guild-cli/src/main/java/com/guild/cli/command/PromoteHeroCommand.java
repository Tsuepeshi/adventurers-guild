package com.guild.cli.command;

import com.guild.cli.InputHelper;
import com.guild.core.model.Hero;
import com.guild.core.model.HeroRank;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class PromoteHeroCommand implements Command {
    private final GuildService service;

    public PromoteHeroCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Повысить ранг героя (решение работника гильдии)";
    }

    @Override
    public void execute(Scanner scanner) {
        List<Hero> eligible = service.getHeroesEligibleForPromotion();
        if (eligible.isEmpty()) {
            System.out.println("Сейчас нет героев, накопивших достаточно опыта для повышения.");
            return;
        }

        System.out.println(" --- КАНДИДАТЫ НА ПОВЫШЕНИЕ РАНГА ---");
        for (Hero hero : eligible) {
            HeroRank current = hero.getRank();
            HeroRank next = current.next().orElse(current);
            System.out.printf("ID=%d | %s | %s -> %s (опыт: %d/%d)%n",
                    hero.getId(), hero.getName(), current, next,
                    hero.getExperience(), current.getRequiredExperienceForNext());
        }

        Long heroId = InputHelper.readLong(scanner, "ID героя для повышения");

        if (!service.canPromoteHero(heroId)) {
            System.out.println("Герой #" + heroId + " не готов к повышению.");
            return;
        }

        if (InputHelper.readConfirmation(scanner, "Работник гильдии подтверждает повышение ранга?")) {
            Hero promoted = service.promoteHero(heroId);
            System.out.println("Повышение утверждено! Новый статус: " + promoted);
        } else {
            System.out.println("Повышение отклонено работником гильдии.");
        }
    }
}
