package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.QuitEventController;

public class QuitCommand implements Command {

    final private QuitEventController receiver;

    public QuitCommand(QuitEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.quit();
    }

}
