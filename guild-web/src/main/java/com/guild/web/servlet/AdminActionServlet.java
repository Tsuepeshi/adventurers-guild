package com.guild.web.servlet;

import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestRank;
import com.guild.core.model.Skill;
import com.guild.core.model.Trophy;
import com.guild.core.model.TrophyRarity;
import com.guild.core.model.User;
import com.guild.core.model.UserRole;
import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/admin/action")
public class AdminActionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (user.getRole() != UserRole.WORKER) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Действия доступны только работнику гильдии");
            return;
        }

        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        String action = req.getParameter("action");
        String flashSuccess = null;
        String flashError = null;

        try {
            if (action == null || action.isBlank()) {
                throw new IllegalArgumentException("Не указано действие.");
            }
            switch (action) {
                case "createGuild" -> {
                    String city = req.getParameter("city");
                    int reputation = parseIntField(req.getParameter("reputation"), "Репутация");
                    if (reputation < 0) {
                        throw new IllegalArgumentException("Репутация не может быть отрицательной.");
                    }
                    service.createGuild(city, reputation);
                    flashSuccess = "Филиал добавлен.";
                }
                case "registerHero" -> {
                    String name = req.getParameter("name");
                    HeroClass heroClass = parseEnumField(HeroClass.class,
                            req.getParameter("heroClass"), "Класс героя");
                    int level = parseIntField(req.getParameter("level"), "Уровень");
                    long guildId = parseLongField(req.getParameter("guildId"), "Филиал");
                    Hero hero = service.registerHero(name, heroClass, level, guildId);
                    flashSuccess = "Герой «" + hero.getName() + "» зарегистрирован.";
                }
                case "createQuest" -> {
                    String title = req.getParameter("title");
                    QuestRank rank = parseEnumField(QuestRank.class,
                            req.getParameter("rank"), "Ранг квеста");
                    int rewardGold = parseIntField(req.getParameter("rewardGold"), "Награда");
                    long guildId = parseLongField(req.getParameter("guildId"), "Филиал");
                    Quest quest = service.createQuest(title, rank, rewardGold, guildId);
                    flashSuccess = "Квест «" + quest.getTitle() + "» создан.";
                }
                case "deleteQuest" -> {
                    long questId = parseLongField(req.getParameter("questId"), "Квест");
                    service.deleteQuest(questId);
                    flashSuccess = "Квест удалён.";
                }
                case "assignQuest" -> {
                    long heroId = parseLongField(req.getParameter("heroId"), "Герой");
                    long questId = parseLongField(req.getParameter("questId"), "Квест");
                    service.assignQuest(heroId, questId);
                    flashSuccess = "Контракт заключён.";
                }
                case "completeContract" -> {
                    long contractId = parseLongField(req.getParameter("contractId"), "Контракт");
                    service.completeContract(contractId);
                    flashSuccess = "Контракт завершён, награда начислена.";
                }
                case "promoteHero" -> {
                    long heroId = parseLongField(req.getParameter("heroId"), "Герой");
                    Hero hero = service.promoteHero(heroId);
                    flashSuccess = "Герой «" + hero.getName() + "» повышен до ранга " + hero.getRank() + ".";
                }
                case "createSkill" -> {
                    String name = req.getParameter("name");
                    String category = req.getParameter("category");
                    if (category == null || category.isBlank()) {
                        throw new IllegalArgumentException("Категория навыка не может быть пустой.");
                    }
                    Skill skill = service.createSkill(name, category);
                    flashSuccess = "Навык «" + skill.getName() + "» зарегистрирован.";
                }
                case "learnSkill" -> {
                    long heroId = parseLongField(req.getParameter("heroId"), "Герой");
                    long skillId = parseLongField(req.getParameter("skillId"), "Навык");
                    service.learnSkill(heroId, skillId);
                    flashSuccess = "Навык изучен героем.";
                }
                case "registerTrophy" -> {
                    String name = req.getParameter("name");
                    if (name == null || name.isBlank()) {
                        throw new IllegalArgumentException("Название трофея не может быть пустым.");
                    }
                    TrophyRarity rarity = parseEnumField(TrophyRarity.class,
                            req.getParameter("rarity"), "Редкость");
                    int value = parseIntField(req.getParameter("value"), "Стоимость");
                    if (value < 0) {
                        throw new IllegalArgumentException("Стоимость трофея не может быть отрицательной.");
                    }
                    long heroId = parseLongField(req.getParameter("heroId"), "Герой");
                    Trophy trophy = service.registerTrophy(name, rarity, value, heroId);
                    flashSuccess = "Трофей «" + trophy.getName() + "» зарегистрирован.";
                }
                default -> throw new IllegalArgumentException("Неизвестное действие: " + action);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            flashError = e.getMessage();
        }

        if (flashSuccess != null) {
            session.setAttribute("adminFlashSuccess", flashSuccess);
        }
        if (flashError != null) {
            session.setAttribute("adminFlashError", flashError);
        }
        resp.sendRedirect(req.getContextPath() + "/admin");
    }

    private int parseIntField(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Не заполнено поле «" + fieldName + "».");
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + fieldName + "» должно быть целым числом.");
        }
    }

    private long parseLongField(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Не заполнено поле «" + fieldName + "».");
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + fieldName + "» должно быть целым числом.");
        }
    }

    private <E extends Enum<E>> E parseEnumField(Class<E> enumType, String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Не выбрано поле «" + fieldName + "».");
        }
        try {
            return Enum.valueOf(enumType, value.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Некорректное значение поля «" + fieldName + "».");
        }
    }
}
