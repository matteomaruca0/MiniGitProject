package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class EditFileCommand implements Command {

    final private FileEventController receiver;

    public EditFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.editFile();
    }

}
