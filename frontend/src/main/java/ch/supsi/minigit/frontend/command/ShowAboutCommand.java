package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.AboutEventController;

public class ShowAboutCommand implements Command {

    final private AboutEventController receiver;

    public ShowAboutCommand(AboutEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showAbout();
    }

}
