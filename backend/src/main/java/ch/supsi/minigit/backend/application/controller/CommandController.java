package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.CommandControllerInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandHandler;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;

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
}
