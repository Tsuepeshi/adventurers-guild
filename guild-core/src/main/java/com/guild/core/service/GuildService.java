package com.guild.core.service;

import com.guild.core.model.*;
import com.guild.core.repository.*;

import java.time.LocalDateTime;
import java.util.List;

public class GuildService {
    private final GuildRepository guildRepository;
    private final HeroRepository heroRepository;
    private final QuestRepository questRepository;
    private final ContractRepository contractRepository;
    private final TrophyRepository trophyRepository;
    private final SkillRepository skillRepository;

    public GuildService(GuildRepository guildRepository,
                        HeroRepository heroRepository,
                        QuestRepository questRepository,
                        ContractRepository contractRepository,
                        TrophyRepository trophyRepository,
                        SkillRepository skillRepository) {
        this.guildRepository = guildRepository;
        this.heroRepository = heroRepository;
        this.questRepository = questRepository;
        this.contractRepository = contractRepository;
        this.trophyRepository = trophyRepository;
        this.skillRepository = skillRepository;
    }

    public Guild createGuild(String city, int reputation) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Название города не может быть пустым.");
        }
        return guildRepository.save(new Guild(null, city.trim(), reputation));
    }

    public Hero registerHero(String name, HeroClass heroClass, int level, Long guildId) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя героя не может быть пустым.");
        }
        if (level < 1) {
            throw new IllegalArgumentException("Уровень героя должен быть не меньше 1.");
        }
        guildRepository.findById(guildId)
                .orElseThrow(() -> new IllegalArgumentException("Филиал гильдии с ID " + guildId + " не найден."));

        Hero hero = new Hero(null, name.trim(), heroClass, level, 50, guildId);
        return heroRepository.save(hero);
    }

    public Quest createQuest(String title, QuestRank rank, int rewardGold, Long guildId) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название квеста не может быть пустым.");
        }
        if (rewardGold <= 0) {
            throw new IllegalArgumentException("Награда должна быть больше нуля.");
        }
        guildRepository.findById(guildId)
                .orElseThrow(() -> new IllegalArgumentException("Филиал гильдии с ID " + guildId + " не найден."));

        Quest quest = new Quest(null, title.trim(), rank, rewardGold, QuestStatus.OPEN, guildId);
        return questRepository.save(quest);
    }

    public void deleteQuest(Long questId) {
        questRepository.findById(questId)
                .orElseThrow(() -> new IllegalArgumentException("Квест с ID " + questId + " не найден."));
        boolean hasContracts = contractRepository.findAll().stream()
                .anyMatch(c -> questId.equals(c.getQuestId()));
        if (hasContracts) {
            throw new IllegalStateException("Нельзя удалить квест: по нему уже есть контракты.");
        }
        questRepository.deleteById(questId);
    }

    public Skill createSkill(String name, String category) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название навыка не может быть пустым.");
        }
        return skillRepository.save(new Skill(null, name.trim(), category.trim().toUpperCase()));
    }

    public void learnSkill(Long heroId, Long skillId) {
        heroRepository.findById(heroId)
                .orElseThrow(() -> new IllegalArgumentException("Герой с ID " + heroId + " не найден."));
        skillRepository.findById(skillId)
                .orElseThrow(() -> new IllegalArgumentException("Навык с ID " + skillId + " не найден."));
        skillRepository.assignSkillToHero(heroId, skillId);
    }

    public Contract assignQuest(Long heroId, Long questId) {
        Hero hero = heroRepository.findById(heroId)
                .orElseThrow(() -> new IllegalArgumentException("Герой с ID " + heroId + " не найден."));
        Quest quest = questRepository.findById(questId)
                .orElseThrow(() -> new IllegalArgumentException("Квест с ID " + questId + " не найден."));

        if (quest.getStatus() != QuestStatus.OPEN) {
            throw new IllegalStateException("Квест недоступен (текущий статус: " + quest.getStatus() + ").");
        }
        if (!hero.getRank().canAccept(quest.getRank())) {
            throw new IllegalStateException(String.format(
                    "Ранг героя (%s) слишком низок для квеста ранга %s (требуется минимум %s).",
                    hero.getRank(), quest.getRank(), quest.getRank().getMinRequiredRank()
            ));
        }

        quest.setStatus(QuestStatus.IN_PROGRESS);
        questRepository.save(quest);

        Contract contract = new Contract(null, heroId, questId, LocalDateTime.now(), false);
        return contractRepository.save(contract);
    }

    public void completeContract(Long contractId) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new IllegalArgumentException("Контракт с ID " + contractId + " не найден."));
        if (contract.isCompleted()) {
            throw new IllegalStateException("Контракт уже выполнен.");
        }

        Hero hero = heroRepository.findById(contract.getHeroId())
                .orElseThrow(() -> new IllegalStateException("Герой контракта не найден."));
        Quest quest = questRepository.findById(contract.getQuestId())
                .orElseThrow(() -> new IllegalStateException("Квест контракта не найден."));

        contract.setCompleted(true);
        contractRepository.save(contract);

        quest.setStatus(QuestStatus.COMPLETED);
        questRepository.save(quest);

        hero.setGold(hero.getGold() + quest.getRewardGold());
        hero.setLevel(hero.getLevel() + 1);
        hero.setExperience(hero.getExperience() + quest.getRank().getExperienceReward());
        heroRepository.save(hero);
    }

    public boolean canPromoteHero(Long heroId) {
        Hero hero = heroRepository.findById(heroId)
                .orElseThrow(() -> new IllegalArgumentException("Герой с ID " + heroId + " не найден."));
        return hero.getRank().hasNext()
                && hero.getExperience() >= hero.getRank().getRequiredExperienceForNext();
    }

    public List<Hero> getHeroesEligibleForPromotion() {
        return heroRepository.findAll().stream()
                .filter(hero -> hero.getRank().hasNext()
                        && hero.getExperience() >= hero.getRank().getRequiredExperienceForNext())
                .toList();
    }

    public Hero promoteHero(Long heroId) {
        Hero hero = heroRepository.findById(heroId)
                .orElseThrow(() -> new IllegalArgumentException("Герой с ID " + heroId + " не найден."));

        HeroRank currentRank = hero.getRank();
        if (!currentRank.hasNext()) {
            throw new IllegalStateException("Герой уже достиг максимального ранга " + currentRank + ".");
        }

        int requiredExp = currentRank.getRequiredExperienceForNext();
        if (hero.getExperience() < requiredExp) {
            throw new IllegalStateException(String.format(
                    "Недостаточно опыта для повышения с ранга %s: накоплено %d, требуется %d.",
                    currentRank, hero.getExperience(), requiredExp
            ));
        }

        HeroRank nextRank = currentRank.next().orElseThrow();
        hero.setExperience(hero.getExperience() - requiredExp);
        hero.setRank(nextRank);
        return heroRepository.save(hero);
    }

    public Trophy registerTrophy(String name, TrophyRarity rarity, int value, Long heroId) {
        heroRepository.findById(heroId)
                .orElseThrow(() -> new IllegalArgumentException("Герой с ID " + heroId + " не найден."));
        Trophy trophy = new Trophy(null, name.trim(), rarity, value, heroId);
        return trophyRepository.save(trophy);
    }

    public List<Guild> getAllGuilds() { return guildRepository.findAll(); }
    public List<Hero> getAllHeroes() { return heroRepository.findAll(); }
    public List<Quest> getAllQuests() { return questRepository.findAll(); }
    public List<Contract> getAllContracts() { return contractRepository.findAll(); }
    public List<Trophy> getAllTrophies() { return trophyRepository.findAll(); }
    public List<Skill> getAllSkills() { return skillRepository.findAll(); }
}
