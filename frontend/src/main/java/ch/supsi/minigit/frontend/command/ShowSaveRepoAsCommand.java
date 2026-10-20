package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class ShowSaveRepoAsCommand implements Command{

    final private RepositoryEventController receiver;

    public ShowSaveRepoAsCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showSaveRepoAsDialog();
    }
}
