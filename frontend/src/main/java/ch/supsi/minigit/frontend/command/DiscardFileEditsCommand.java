package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class DiscardFileEditsCommand implements Command {

    final private FileEventController receiver;

    public DiscardFileEditsCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.discardEditsAndContinue();
    }

}
