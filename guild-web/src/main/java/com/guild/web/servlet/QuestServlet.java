package com.guild.web.servlet;

import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestStatus;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/quests")
public class QuestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        String statusParam = req.getParameter("status");
        QuestStatus selected = null;
        if (statusParam != null && !statusParam.isBlank()) {
            try {
                selected = QuestStatus.valueOf(statusParam.trim().toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }

        List<Quest> allQuests = service.getAllQuests();
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        Hero activeHero = null;
        Map<Long, Boolean> takeableQuests = new HashMap<>();

        if (user != null && user.getRole() == UserRole.ADVENTURER && user.getHeroId() != null) {
            final Long heroId = user.getHeroId();
            activeHero = service.getAllHeroes().stream()
                    .filter(h -> h.getId().equals(heroId))
                    .findFirst()
                    .orElse(null);
            if (activeHero != null) {
                for (Quest quest : allQuests) {
                    if (quest.getStatus() == QuestStatus.OPEN
                            && activeHero.getRank().canAccept(quest.getRank())) {
                        takeableQuests.put(quest.getId(), true);
                    }
                }
            }
        }

        List<Quest> quests = allQuests;
        if (selected != null) {
            final QuestStatus status = selected;
            quests = allQuests.stream().filter(q -> q.getStatus() == status).toList();
        }

        Map<Long, String> guildCities = service.getAllGuilds().stream()
                .collect(Collectors.toMap(Guild::getId, Guild::getCity));

        if (session != null) {
            Object flashSuccess = session.getAttribute("questFlashSuccess");
            Object flashError = session.getAttribute("questFlashError");
            if (flashSuccess != null) {
                req.setAttribute("flashSuccess", flashSuccess);
                session.removeAttribute("questFlashSuccess");
            }
            if (flashError != null) {
                req.setAttribute("flashError", flashError);
                session.removeAttribute("questFlashError");
            }
        }

        req.setAttribute("quests", quests);
        req.setAttribute("guildCities", guildCities);
        req.setAttribute("selectedStatus", selected == null ? "ALL" : selected.name());
        req.setAttribute("activeHero", activeHero);
        req.setAttribute("takeableQuests", takeableQuests);
        req.getRequestDispatcher("/WEB-INF/views/quests.jsp").forward(req, resp);
    }
}
