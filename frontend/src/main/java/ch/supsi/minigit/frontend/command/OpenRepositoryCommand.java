package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class OpenRepositoryCommand implements Command{

    private RepositoryEventController receiver;
    private String repoPlace;

    public OpenRepositoryCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    public void setNameRepo(String nameRepo) {
        this.repoPlace = nameRepo;
    }

    @Override
    public void execute() {
        receiver.openRepository(repoPlace);
    }
}
