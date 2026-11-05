package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class SaveFileCommand implements Command {

    final private FileEventController receiver;

    public SaveFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.saveFile();
    }

}
