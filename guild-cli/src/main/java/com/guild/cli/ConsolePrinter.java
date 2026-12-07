package com.guild.cli;

import com.guild.core.model.*;
import com.guild.core.service.GuildService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ConsolePrinter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ConsolePrinter() {}

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("  " + title);
        System.out.println("================================================================================");
    }

    public static void printGuildsTable(List<Guild> guilds) {
        System.out.printf(" --- ФИЛИАЛЫ ГИЛЬДИИ (%d) ---%n", guilds.size());
        if (guilds.isEmpty()) {
            System.out.println("  (пусто)");
            return;
        }
        System.out.printf("  %-4s | %-22s | %-10s%n", "ID", "Город", "Репутация");
        System.out.println("  -----+------------------------+-----------");
        for (Guild g : guilds) {
            System.out.printf("  %-4d | %-22s | %-10d%n",
                    g.getId(), truncate(g.getCity(), 22), g.getReputation());
        }
    }

    public static void printHeroesTable(List<Hero> heroes, GuildService service) {
        Map<Long, String> guildNames = guildNameMap(service);
        Map<Long, String> skillNames = skillNameMap(service);

        System.out.printf(" --- РЕЕСТР АВАНТЮРИСТОВ (%d) ---%n", heroes.size());
        if (heroes.isEmpty()) {
            System.out.println("  (пусто)");
            return;
        }
        System.out.printf("  %-4s | %-16s | %-8s | %-4s | %-22s | %-4s | %-7s | %-14s | %s%n",
                "ID", "Имя", "Класс", "Ранг", "Опыт", "Ур.", "Золото", "Филиал", "Навыки");
        System.out.println("  -----+------------------+----------+------+------------------------+------+---------+----------------+--------------------");
        for (Hero h : heroes) {
            String exp = formatExpProgress(h);
            String guild = guildNames.getOrDefault(h.getGuildId(), "#" + h.getGuildId());
            String skills = h.getSkillIds().isEmpty()
                    ? "-"
                    : h.getSkillIds().stream()
                    .map(id -> skillNames.getOrDefault(id, "#" + id))
                    .collect(Collectors.joining(", "));
            System.out.printf("  %-4d | %-16s | %-8s | %-4s | %-22s | %-4d | %-7d | %-14s | %s%n",
                    h.getId(),
                    truncate(h.getName(), 16),
                    h.getHeroClass(),
                    h.getRank(),
                    exp,
                    h.getLevel(),
                    h.getGold(),
                    truncate(guild, 14),
                    truncate(skills, 28));
        }
    }

    public static void printHeroDossier(Hero hero, GuildService service) {
        Map<Long, String> guildNames = guildNameMap(service);
        Map<Long, Skill> skillMap = service.getAllSkills().stream()
                .collect(Collectors.toMap(Skill::getId, s -> s));
        Map<Long, Quest> questMap = service.getAllQuests().stream()
                .collect(Collectors.toMap(Quest::getId, q -> q));

        printHeader("ДОСЬЕ АВАНТЮРИСТА: " + hero.getName() + " (#" + hero.getId() + ")");
        System.out.printf("  Класс:   %s%n", hero.getHeroClass());
        System.out.printf("  Филиал:  %s%n", guildNames.getOrDefault(hero.getGuildId(), "#" + hero.getGuildId()));
        System.out.printf("  Уровень: %d%n", hero.getLevel());
        System.out.printf("  Золото:  %d%n", hero.getGold());
        System.out.printf("  Ранг:    %s%n", hero.getRank());
        System.out.printf("  Опыт:    %s%n", formatExpProgress(hero));

        if (hero.getRank().hasNext() && hero.getExperience() >= hero.getRank().getRequiredExperienceForNext()) {
            HeroRank next = hero.getRank().next().orElse(hero.getRank());
            System.out.printf("  Статус:  [*] Готов к повышению до ранга %s (ожидает решения работника гильдии)%n", next);
        }

        System.out.println("  Навыки:");
        if (hero.getSkillIds().isEmpty()) {
            System.out.println("    (нет изученных навыков)");
        } else {
            for (Long skillId : hero.getSkillIds()) {
                Skill skill = skillMap.get(skillId);
                if (skill != null) {
                    System.out.printf("    - %s [%s]%n", skill.getName(), skill.getCategory());
                }
            }
        }

        List<Contract> heroContracts = service.getAllContracts().stream()
                .filter(c -> c.getHeroId().equals(hero.getId()))
                .toList();
        System.out.println("  Контракты:");
        if (heroContracts.isEmpty()) {
            System.out.println("    (контрактов нет)");
        } else {
            for (Contract c : heroContracts) {
                Quest q = questMap.get(c.getQuestId());
                String questTitle = q != null ? q.getTitle() + " [" + q.getRank() + "]" : "Квест #" + c.getQuestId();
                String state = c.isCompleted() ? "ВЫПОЛНЕН" : "В РАБОТЕ";
                System.out.printf("    - #%d | %s | %s | %s%n",
                        c.getId(), questTitle, state, c.getSignedAt().format(DATE_FORMAT));
            }
        }

        List<Trophy> heroTrophies = service.getAllTrophies().stream()
                .filter(t -> t.getOwnerHeroId().equals(hero.getId()))
                .toList();
        System.out.println("  Трофеи:");
        if (heroTrophies.isEmpty()) {
            System.out.println("    (трофеев нет)");
        } else {
            for (Trophy t : heroTrophies) {
                System.out.printf("    - %s [%s, ценность: %d зол.]%n", t.getName(), t.getRarity(), t.getEstimatedValue());
            }
        }
    }

    public static void printQuestsTable(String title, List<Quest> quests, GuildService service) {
        Map<Long, String> guildNames = guildNameMap(service);

        System.out.printf(" --- %s (%d) ---%n", title, quests.size());
        if (quests.isEmpty()) {
            System.out.println("  (пусто)");
            return;
        }
        System.out.printf("  %-4s | %-4s | %-30s | %-7s | %-7s | %-6s | %-14s | %-11s%n",
                "ID", "Ранг", "Название", "Мин.ур.", "Золото", "Опыт", "Филиал", "Статус");
        System.out.println("  -----+------+--------------------------------+---------+---------+--------+----------------+------------");
        for (Quest q : quests) {
            String guild = guildNames.getOrDefault(q.getGuildId(), "#" + q.getGuildId());
            System.out.printf("  %-4d | %-4s | %-30s | %-7d | %-7d | +%-5d | %-14s | %-11s%n",
                    q.getId(),
                    q.getRank(),
                    truncate(q.getTitle(), 30),
                    q.getRank().getMinRequiredLevel(),
                    q.getRewardGold(),
                    q.getRank().getExperienceReward(),
                    truncate(guild, 14),
                    q.getStatus());
        }
    }

    public static void printContractsTable(String title, List<Contract> contracts, GuildService service) {
        Map<Long, String> heroNames = service.getAllHeroes().stream()
                .collect(Collectors.toMap(Hero::getId, Hero::getName));
        Map<Long, Quest> questMap = service.getAllQuests().stream()
                .collect(Collectors.toMap(Quest::getId, q -> q));

        System.out.printf(" --- %s (%d) ---%n", title, contracts.size());
        if (contracts.isEmpty()) {
            System.out.println("  (пусто)");
            return;
        }
        System.out.printf("  %-4s | %-18s | %-30s | %-16s | %-10s%n",
                "ID", "Авантюрист", "Квест", "Подписан", "Статус");
        System.out.println("  -----+--------------------+--------------------------------+------------------+-----------");
        for (Contract c : contracts) {
            String hero = heroNames.getOrDefault(c.getHeroId(), "#" + c.getHeroId());
            Quest q = questMap.get(c.getQuestId());
            String questLabel = q != null ? q.getTitle() + " [" + q.getRank() + "]" : "#" + c.getQuestId();
            System.out.printf("  %-4d | %-18s | %-30s | %-16s | %-10s%n",
                    c.getId(),
                    truncate(hero, 18),
                    truncate(questLabel, 30),
                    c.getSignedAt().format(DATE_FORMAT),
                    c.isCompleted() ? "ВЫПОЛНЕН" : "В РАБОТЕ");
        }
    }

    public static void printSkillsTable(List<Skill> skills) {
        System.out.printf(" --- НАВЫКИ (%d) ---%n", skills.size());
        if (skills.isEmpty()) {
            System.out.println("  (пусто)");
            return;
        }
        System.out.printf("  %-4s | %-24s | %-14s%n", "ID", "Название", "Категория");
        System.out.println("  -----+--------------------------+---------------");
        for (Skill s : skills) {
            System.out.printf("  %-4d | %-24s | %-14s%n",
                    s.getId(), truncate(s.getName(), 24), truncate(s.getCategory(), 14));
        }
    }

    public static void printTrophiesTable(List<Trophy> trophies, GuildService service) {
        Map<Long, String> heroNames = service.getAllHeroes().stream()
                .collect(Collectors.toMap(Hero::getId, Hero::getName));

        System.out.printf(" --- ТРОФЕИ И АРТЕФАКТЫ (%d) ---%n", trophies.size());
        if (trophies.isEmpty()) {
            System.out.println("  (пусто)");
            return;
        }
        System.out.printf("  %-4s | %-26s | %-10s | %-10s | %-18s%n",
                "ID", "Название", "Редкость", "Стоимость", "Владелец");
        System.out.println("  -----+----------------------------+------------+------------+-------------------");
        for (Trophy t : trophies) {
            String owner = heroNames.getOrDefault(t.getOwnerHeroId(), "#" + t.getOwnerHeroId());
            System.out.printf("  %-4d | %-26s | %-10s | %-10d | %-18s%n",
                    t.getId(), truncate(t.getName(), 26), t.getRarity(), t.getEstimatedValue(), truncate(owner, 18));
        }
    }

    public static String formatExpProgress(Hero hero) {
        if (!hero.getRank().hasNext()) {
            return hero.getExperience() + " XP (MAX)";
        }
        int required = hero.getRank().getRequiredExperienceForNext();
        String ready = hero.getExperience() >= required ? " [*]" : "";
        return hero.getExperience() + "/" + required + " XP" + ready;
    }

    private static Map<Long, String> guildNameMap(GuildService service) {
        return service.getAllGuilds().stream()
                .collect(Collectors.toMap(Guild::getId, Guild::getCity));
    }

    private static Map<Long, String> skillNameMap(GuildService service) {
        return service.getAllSkills().stream()
                .collect(Collectors.toMap(Skill::getId, Skill::getName));
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }
}
