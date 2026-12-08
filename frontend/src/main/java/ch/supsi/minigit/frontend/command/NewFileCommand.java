package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class NewFileCommand implements Command {

    final private FileEventController receiver;

    private String fileName;

    public NewFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public void execute() {
        receiver.createFile(this.fileName);
    }

}
