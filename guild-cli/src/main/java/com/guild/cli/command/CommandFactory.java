package com.guild.cli.command;

import com.guild.core.service.GuildService;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class CommandFactory {
    private final Map<String, Command> commands = new LinkedHashMap<>();

    public CommandFactory(GuildService service) {
        commands.put("1", new RegisterHeroCommand(service));
        commands.put("2", new LearnSkillCommand(service));
        commands.put("3", new PromoteHeroCommand(service));

        commands.put("4", new CreateQuestCommand(service));
        commands.put("5", new AssignQuestCommand(service));
        commands.put("6", new CompleteContractCommand(service));
        commands.put("7", new RegisterTrophyCommand(service));

        commands.put("8", new BrowseGuildCommand(service));
    }

    public Optional<Command> getCommand(String key) {
        return Optional.ofNullable(commands.get(key));
    }

    public Map<String, Command> getAllCommands() {
        return commands;
    }
}
