package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;

import java.util.List;

public class CommandExecutionController implements CommandEventController {

    private static CommandExecutionController myself;

    private final CommandEventHandler commandModel;

    protected CommandExecutionController() {
        this.commandModel = MiniGitModel.getInstance();
    }

    public static CommandExecutionController getInstance() {
        if (myself == null) {
            myself = new CommandExecutionController();
        }

        return myself;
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
