package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class ShowNewFileCommand implements Command {

    final private FileEventController receiver;

    public ShowNewFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showNewFileDialog();
    }

}
