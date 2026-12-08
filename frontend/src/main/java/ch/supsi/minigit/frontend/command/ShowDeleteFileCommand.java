package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class ShowDeleteFileCommand implements Command {

    final private FileEventController receiver;

    public ShowDeleteFileCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showDeleteFileDialog();
    }

}
