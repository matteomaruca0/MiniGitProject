package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class SelectFileCommand implements Command {

    final private FileEventController receiver;

    private String fileName;

    public SelectFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public void execute() {
        receiver.selectFile(this.fileName);
    }

}
