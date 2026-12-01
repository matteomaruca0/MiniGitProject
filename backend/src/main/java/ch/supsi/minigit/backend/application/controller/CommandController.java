package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.CommandControllerInterface;
import com.google.inject.Inject;

import java.util.List;

public class CommandController implements CommandControllerInterface {

    private final CommandBusinessInterface commandHandler;

    @Inject
    protected CommandController(CommandBusinessInterface commandHandler) {
        this.commandHandler = commandHandler;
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
