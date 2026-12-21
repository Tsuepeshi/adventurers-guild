package com.guild.web.servlet;

import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.Quest;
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
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/guilds", "/guilds/*"})
public class GuildServlet extends HttpServlet {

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

        long guildId;
        try {
            guildId = Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Филиал не найден");
            return;
        }

        Guild guild = service.getAllGuilds().stream()
                .filter(g -> g.getId() != null && g.getId().equals(guildId))
                .findFirst()
                .orElse(null);
        if (guild == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Филиал не найден");
            return;
        }

        List<Hero> guildHeroes = service.getAllHeroes().stream()
                .filter(h -> guildId == (h.getGuildId() == null ? -1L : h.getGuildId()))
                .toList();
        List<Quest> guildQuests = service.getAllQuests().stream()
                .filter(q -> guildId == (q.getGuildId() == null ? -1L : q.getGuildId()))
                .toList();

        req.setAttribute("guild", guild);
        req.setAttribute("guildHeroes", guildHeroes);
        req.setAttribute("guildQuests", guildQuests);
        req.getRequestDispatcher("/WEB-INF/views/guild-detail.jsp").forward(req, resp);
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp, GuildService service)
            throws ServletException, IOException {
        List<Guild> guilds = service.getAllGuilds();
        String selectedQ = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
        if (!selectedQ.isEmpty()) {
            String qLower = selectedQ.toLowerCase();
            guilds = guilds.stream()
                    .filter(g -> g.getCity() != null && g.getCity().toLowerCase().contains(qLower))
                    .toList();
        }

        Map<Long, Long> heroCounts = service.getAllHeroes().stream()
                .filter(h -> h.getGuildId() != null)
                .collect(Collectors.groupingBy(Hero::getGuildId, Collectors.counting()));
        Map<Long, Long> questCounts = service.getAllQuests().stream()
                .filter(q -> q.getGuildId() != null)
                .collect(Collectors.groupingBy(Quest::getGuildId, Collectors.counting()));

        req.setAttribute("guilds", guilds);
        req.setAttribute("heroCounts", heroCounts);
        req.setAttribute("questCounts", questCounts);
        req.setAttribute("selectedQ", selectedQ);
        req.getRequestDispatcher("/WEB-INF/views/guilds.jsp").forward(req, resp);
    }
}
