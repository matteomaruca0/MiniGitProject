package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.CommandControllerInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandHandler;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;

import java.util.List;

public class CommandController implements CommandControllerInterface {

    private static CommandController myself;

    private final CommandBusinessInterface commandHandler;

    protected CommandController() {
        this.commandHandler = CommandHandler.getInstance();
    }

    public static CommandController getInstance() {
        if (myself == null) {
            myself = new CommandController();
        }

        return myself;
    }

    @Override
    public CommandResult executeCommand(String commandLine, Client client) {
        return this.commandHandler.execute(commandLine, client);
    }

    @Override
    public List<String> getHelp() {
        // help is offered by both clients and shows the same commands to both
        return this.commandHandler.execute(CommandSynopsis.HELP.getCommand(), Client.GUI).output();
    }
}
