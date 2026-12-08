package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.QuitEventController;

public class ConfirmQuitCommand implements Command {

    final private QuitEventController receiver;

    public ConfirmQuitCommand(QuitEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.confirmQuit();
    }

}
