package com.guild.web;

import com.guild.core.factory.ApplicationFactory;
import com.guild.core.service.AuthService;
import com.guild.core.service.GuildService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class GuildContextListener implements ServletContextListener {

    public static final String GUILD_SERVICE_ATTRIBUTE = "guildService";
    public static final String AUTH_SERVICE_ATTRIBUTE = "authService";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        GuildService guildService =
                ApplicationFactory.createGuildService(ApplicationFactory.StorageType.POSTGRESQL);
        AuthService authService =
                ApplicationFactory.createAuthService(ApplicationFactory.StorageType.POSTGRESQL);
        context.setAttribute(GUILD_SERVICE_ATTRIBUTE, guildService);
        context.setAttribute(AUTH_SERVICE_ATTRIBUTE, authService);
        context.log("GuildService and AuthService initialized with PostgreSQL storage");
    }
}
