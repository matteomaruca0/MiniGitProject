package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class ShowOpenRepositoryCommand implements Command{

    private RepositoryEventController receiver;

    public ShowOpenRepositoryCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showFileChooserDialog();
    }
}
