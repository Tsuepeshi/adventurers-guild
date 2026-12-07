package com.guild.cli.command;

import com.guild.cli.InputHelper;
import com.guild.core.model.Contract;
import com.guild.core.service.GuildService;

import java.util.List;
import java.util.Scanner;

public class CompleteContractCommand implements Command {
    private final GuildService service;

    public CompleteContractCommand(GuildService service) {
        this.service = service;
    }

    @Override
    public String getDescription() {
        return "Закрыть контракт (выдать награду и повысить уровень)";
    }

    @Override
    public void execute(Scanner scanner) {
        List<Contract> activeContracts = service.getAllContracts().stream()
                .filter(c -> !c.isCompleted())
                .toList();
        if (activeContracts.isEmpty()) {
            System.out.println("Активных незавершённых контрактов нет.");
            return;
        }

        com.guild.cli.ConsolePrinter.printContractsTable("АКТИВНЫЕ КОНТРАКТЫ", activeContracts, service);
        Long contractId = InputHelper.readLong(scanner, "ID контракта");

        service.completeContract(contractId);
        System.out.println("Контракт #" + contractId + " выполнен! Герой получил золото, опыт и +1 уровень.");
    }
}
