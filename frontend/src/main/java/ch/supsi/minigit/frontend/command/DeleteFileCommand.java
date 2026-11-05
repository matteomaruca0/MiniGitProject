package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class DeleteFileCommand implements Command {

    final private FileEventController receiver;

    public DeleteFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.deleteFile();
    }

}
