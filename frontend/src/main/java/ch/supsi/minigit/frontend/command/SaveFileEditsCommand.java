package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class SaveFileEditsCommand implements Command {

    final private FileEventController receiver;

    public SaveFileEditsCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.saveEditsAndContinue();
    }

}
