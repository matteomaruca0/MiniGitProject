package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class ShowNewRepoCommand implements Command{

    final private RepositoryEventController receiver;

    public ShowNewRepoCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showNewRepoDialog();
    }
}
