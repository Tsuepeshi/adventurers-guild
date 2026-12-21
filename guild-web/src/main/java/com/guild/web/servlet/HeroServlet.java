package com.guild.web.servlet;

import com.guild.core.model.Contract;
import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.model.HeroRank;
import com.guild.core.model.Quest;
import com.guild.core.model.Skill;
import com.guild.core.model.Trophy;
import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/heroes", "/heroes/*"})
public class HeroServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.isBlank() || "/".equals(pathInfo)) {
            showList(req, resp, service);
            return;
        }

        String rawId = pathInfo.substring(1);
        if (rawId.endsWith("/")) {
            rawId = rawId.substring(0, rawId.length() - 1);
        }

        long heroId;
        try {
            heroId = Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Герой не найден");
            return;
        }

        Hero hero = service.getAllHeroes().stream()
                .filter(h -> h.getId() != null && h.getId().equals(heroId))
                .findFirst()
                .orElse(null);

        if (hero == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Герой не найден");
            return;
        }

        Guild guild = service.getAllGuilds().stream()
                .filter(g -> g.getId().equals(hero.getGuildId()))
                .findFirst()
                .orElse(null);

        Set<Long> skillIds = hero.getSkillIds() == null ? Set.of() : hero.getSkillIds();
        List<Skill> heroSkills = service.getAllSkills().stream()
                .filter(s -> skillIds.contains(s.getId()))
                .toList();
        List<Contract> contracts = service.getAllContracts().stream()
                .filter(c -> hero.getId().equals(c.getHeroId()))
                .toList();
        List<Trophy> trophies = service.getAllTrophies().stream()
                .filter(t -> hero.getId().equals(t.getOwnerHeroId()))
                .toList();
        Map<Long, String> questTitles = service.getAllQuests().stream()
                .collect(Collectors.toMap(Quest::getId, Quest::getTitle));

        req.setAttribute("hero", hero);
        req.setAttribute("guild", guild);
        req.setAttribute("heroSkills", heroSkills);
        req.setAttribute("contracts", contracts);
        req.setAttribute("trophies", trophies);
        req.setAttribute("questTitles", questTitles);
        req.getRequestDispatcher("/WEB-INF/views/hero-detail.jsp").forward(req, resp);
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp, GuildService service)
            throws ServletException, IOException {
        List<Guild> guilds = service.getAllGuilds();
        List<Hero> heroes = service.getAllHeroes();

        String selectedQ = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        HeroClass selectedClass = parseEnum(HeroClass.class, req.getParameter("heroClass"));
        HeroRank selectedRank = parseEnum(HeroRank.class, req.getParameter("rank"));
        Long selectedGuildId = parseLong(req.getParameter("guildId"));

        if (!selectedQ.isEmpty()) {
            String qLower = selectedQ.toLowerCase();
            heroes = heroes.stream()
                    .filter(h -> h.getName() != null && h.getName().toLowerCase().contains(qLower))
                    .toList();
        }
        if (selectedClass != null) {
            final HeroClass heroClass = selectedClass;
            heroes = heroes.stream()
                    .filter(h -> h.getHeroClass() == heroClass)
                    .toList();
        }
        if (selectedRank != null) {
            final HeroRank rank = selectedRank;
            heroes = heroes.stream()
                    .filter(h -> h.getRank() == rank)
                    .toList();
        }
        if (selectedGuildId != null) {
            heroes = heroes.stream()
                    .filter(h -> selectedGuildId.equals(h.getGuildId()))
                    .toList();
        }

        Map<Long, String> guildCities = guilds.stream()
                .collect(Collectors.toMap(Guild::getId, Guild::getCity));

        req.setAttribute("heroes", heroes);
        req.setAttribute("guilds", guilds);
        req.setAttribute("guildCities", guildCities);
        req.setAttribute("heroClasses", HeroClass.values());
        req.setAttribute("heroRanks", HeroRank.values());
        req.setAttribute("selectedQ", selectedQ);
        req.setAttribute("selectedClass", selectedClass == null ? "" : selectedClass.name());
        req.setAttribute("selectedRank", selectedRank == null ? "" : selectedRank.name());
        req.setAttribute("selectedGuildId", selectedGuildId);
        req.getRequestDispatcher("/WEB-INF/views/heroes.jsp").forward(req, resp);
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumType, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
