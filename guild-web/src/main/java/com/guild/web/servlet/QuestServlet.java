package com.guild.web.servlet;

import com.guild.core.model.Guild;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestStatus;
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

        List<Quest> quests = service.getAllQuests();
        if (selected != null) {
            final QuestStatus status = selected;
            quests = quests.stream().filter(q -> q.getStatus() == status).toList();
        }

        Map<Long, String> guildCities = service.getAllGuilds().stream()
                .collect(Collectors.toMap(Guild::getId, Guild::getCity));

        req.setAttribute("quests", quests);
        req.setAttribute("guildCities", guildCities);
        req.setAttribute("selectedStatus", selected == null ? "ALL" : selected.name());
        req.getRequestDispatcher("/WEB-INF/views/quests.jsp").forward(req, resp);
    }
}
