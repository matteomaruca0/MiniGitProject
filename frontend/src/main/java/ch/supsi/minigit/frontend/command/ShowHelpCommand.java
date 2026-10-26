package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.HelpEventController;

public class ShowHelpCommand implements Command {

    final private HelpEventController receiver;

    public ShowHelpCommand(HelpEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showHelp();
    }

}
