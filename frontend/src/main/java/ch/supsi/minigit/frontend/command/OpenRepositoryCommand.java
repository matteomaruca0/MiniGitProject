package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class OpenRepositoryCommand implements Command{

    private RepositoryEventController receiver;
    private String repositoryInfo;

    public OpenRepositoryCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    public void setRepositoryInfo(String repositoryInfo) {
        this.repositoryInfo = repositoryInfo;
    }

    @Override
    public void execute() {
        receiver.openRepository(repositoryInfo);
    }
}
