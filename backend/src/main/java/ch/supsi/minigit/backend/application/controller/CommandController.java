package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.CommandControllerInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandHandler;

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
    public List<String> executeCommand(String commandLine) {
        return this.commandHandler.execute(commandLine);
    }

    @Override
    public List<String> executeCliCommand(String commandLine) {
        return this.commandHandler.executeCli(commandLine);
    }
}
