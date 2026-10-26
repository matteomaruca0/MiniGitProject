package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;

public class ExecuteCliCommandCommand implements Command {

    final private CommandEventController receiver;

    private String userCommand;

    public ExecuteCliCommandCommand(CommandEventController receiver) {
        this.receiver = receiver;
    }

    public void setUserCommand(String s) {
        this.userCommand = s;
    }

    @Override
    public void execute() {
        receiver.executeCliCommand(this.userCommand);
    }

}
