package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class SaveRepositoryCommand implements Command{

    private RepositoryEventController receiver;

    public SaveRepositoryCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.requestSaveRepository();
    }
}
