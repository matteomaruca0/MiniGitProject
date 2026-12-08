package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;

public class ExecuteVCSCommandCommand implements Command {

    final private CommandEventController receiver;

    private String userCommand;

    public ExecuteVCSCommandCommand(CommandEventController receiver) {
        this.receiver = receiver;
    }

    public void setUserCommand(String s) {
        this.userCommand = s;
    }

    @Override
    public void execute() {
        receiver.executeCommand(this.userCommand);
    }

}
