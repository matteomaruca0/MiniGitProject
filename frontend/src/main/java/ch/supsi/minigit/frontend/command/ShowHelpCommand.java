package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;

public class ShowHelpCommand implements Command {

    final private CommandEventController receiver;

    public ShowHelpCommand(CommandEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showHelp();
    }

}
