package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class NewRepositoryCommand implements Command{

    private RepositoryEventController receiver;

    public NewRepositoryCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.newRepository();
    }
}
