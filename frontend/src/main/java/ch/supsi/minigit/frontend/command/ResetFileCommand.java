package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class ResetFileCommand implements Command {

    final private FileEventController receiver;

    public ResetFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.resetFile();
    }

}
