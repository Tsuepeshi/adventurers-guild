package com.guild.web.servlet;

import com.guild.core.model.Contract;
import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestStatus;
import com.guild.core.model.Skill;
import com.guild.core.model.Trophy;
import com.guild.core.model.User;
import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@WebServlet("/cabinet")
public class CabinetServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");

        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        List<Guild> guilds = service.getAllGuilds();
        List<Quest> allQuests = service.getAllQuests();

        Map<Long, String> guildCities = guilds.stream()
                .collect(Collectors.toMap(Guild::getId, Guild::getCity));
        Map<Long, String> questTitles = allQuests.stream()
                .collect(Collectors.toMap(Quest::getId, Quest::getTitle));

        Hero hero = null;
        Guild guild = null;
        List<Skill> heroSkills = new ArrayList<>();
        List<Contract> contracts = new ArrayList<>();
        List<Trophy> trophies = new ArrayList<>();
        List<Quest> availableQuests = new ArrayList<>();

        if (user != null && user.getHeroId() != null) {
            hero = service.getAllHeroes().stream()
                    .filter(h -> h.getId().equals(user.getHeroId()))
                    .findFirst()
                    .orElse(null);
        }

        if (hero != null) {
            final Long heroId = hero.getId();
            final Long heroGuildId = hero.getGuildId();
            final var heroRank = hero.getRank();
            guild = guilds.stream()
                    .filter(g -> g.getId().equals(heroGuildId))
                    .findFirst()
                    .orElse(null);

            Set<Long> skillIds = hero.getSkillIds() == null ? Set.of() : hero.getSkillIds();
            heroSkills = service.getAllSkills().stream()
                    .filter(s -> skillIds.contains(s.getId()))
                    .toList();
            contracts = service.getAllContracts().stream()
                    .filter(c -> heroId.equals(c.getHeroId()))
                    .toList();
            trophies = service.getAllTrophies().stream()
                    .filter(t -> heroId.equals(t.getOwnerHeroId()))
                    .toList();
            availableQuests = allQuests.stream()
                    .filter(q -> q.getStatus() == QuestStatus.OPEN
                            && heroRank.canAccept(q.getRank()))
                    .toList();
        }

        if (session != null) {
            Object flashSuccess = session.getAttribute("cabinetFlashSuccess");
            Object flashError = session.getAttribute("cabinetFlashError");
            if (flashSuccess != null) {
                req.setAttribute("flashSuccess", flashSuccess);
                session.removeAttribute("cabinetFlashSuccess");
            }
            if (flashError != null) {
                req.setAttribute("flashError", flashError);
                session.removeAttribute("cabinetFlashError");
            }
        }

        req.setAttribute("hero", hero);
        req.setAttribute("guild", guild);
        req.setAttribute("heroSkills", heroSkills);
        req.setAttribute("contracts", contracts);
        req.setAttribute("trophies", trophies);
        req.setAttribute("availableQuests", availableQuests);
        req.setAttribute("guildCities", guildCities);
        req.setAttribute("questTitles", questTitles);
        req.getRequestDispatcher("/WEB-INF/views/cabinet/home.jsp").forward(req, resp);
    }
}
