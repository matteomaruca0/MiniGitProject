package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

public class ChangeFileContentCommand implements Command {

    final private FileEventController receiver;

    private String content;

    public ChangeFileContentCommand(FileEventController receiver) {
        this.receiver = receiver;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public void execute() {
        receiver.changeEditedContent(this.content);
    }

}
