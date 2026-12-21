package com.guild.web.servlet;

import com.guild.core.model.Contract;
import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestRank;
import com.guild.core.model.QuestStatus;
import com.guild.core.model.Skill;
import com.guild.core.model.Trophy;
import com.guild.core.model.TrophyRarity;
import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        List<Guild> guilds = service.getAllGuilds();
        List<Hero> heroes = service.getAllHeroes();
        List<Quest> quests = service.getAllQuests();
        List<Contract> contracts = service.getAllContracts();
        List<Skill> skills = service.getAllSkills();
        List<Trophy> trophies = service.getAllTrophies();

        List<Quest> openQuests = quests.stream()
                .filter(q -> q.getStatus() == QuestStatus.OPEN)
                .toList();
        List<Hero> promoteCandidates = service.getHeroesEligibleForPromotion();

        Map<Long, String> guildCities = guilds.stream()
                .collect(Collectors.toMap(Guild::getId, Guild::getCity));
        Map<Long, String> questTitles = quests.stream()
                .collect(Collectors.toMap(Quest::getId, Quest::getTitle));
        Map<Long, String> heroNames = heroes.stream()
                .collect(Collectors.toMap(Hero::getId, Hero::getName));
        Map<Long, Long> questContractCounts = contracts.stream()
                .filter(c -> c.getQuestId() != null)
                .collect(Collectors.groupingBy(Contract::getQuestId, Collectors.counting()));

        HttpSession session = req.getSession(false);
        if (session != null) {
            Object flashSuccess = session.getAttribute("adminFlashSuccess");
            Object flashError = session.getAttribute("adminFlashError");
            if (flashSuccess != null) {
                req.setAttribute("flashSuccess", flashSuccess);
                session.removeAttribute("adminFlashSuccess");
            }
            if (flashError != null) {
                req.setAttribute("flashError", flashError);
                session.removeAttribute("adminFlashError");
            }
        }

        req.setAttribute("guilds", guilds);
        req.setAttribute("heroes", heroes);
        req.setAttribute("quests", quests);
        req.setAttribute("contracts", contracts);
        req.setAttribute("skills", skills);
        req.setAttribute("trophies", trophies);
        req.setAttribute("openQuests", openQuests);
        req.setAttribute("promoteCandidates", promoteCandidates);
        req.setAttribute("guildCities", guildCities);
        req.setAttribute("questTitles", questTitles);
        req.setAttribute("heroNames", heroNames);
        req.setAttribute("questContractCounts", questContractCounts);

        req.setAttribute("guildCount", guilds.size());
        req.setAttribute("heroCount", heroes.size());
        req.setAttribute("questCount", quests.size());
        req.setAttribute("contractCount", contracts.size());
        req.setAttribute("openQuestCount", openQuests.size());
        req.setAttribute("activeContractCount", contracts.stream().filter(c -> !c.isCompleted()).count());

        req.setAttribute("heroClasses", HeroClass.values());
        req.setAttribute("questRanks", QuestRank.values());
        req.setAttribute("trophyRarities", TrophyRarity.values());

        req.getRequestDispatcher("/WEB-INF/views/admin/home.jsp").forward(req, resp);
    }
}
