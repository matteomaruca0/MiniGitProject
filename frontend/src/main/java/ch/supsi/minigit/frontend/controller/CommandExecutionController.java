package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import com.google.inject.Inject;

import java.util.List;

public class CommandExecutionController implements CommandEventController {

    private final CommandEventHandler commandModel;

    @Inject
    protected CommandExecutionController(CommandEventHandler commandModel) {
        this.commandModel = commandModel;
    }

    @Override
    public void executeCommand(String command) {
        // do whatever you must do to execute a command
        this.commandModel.executeCommand(command);
    }

    @Override
    public void executeCliCommand(String command) {
        this.commandModel.executeCliCommand(command);
    }

}
