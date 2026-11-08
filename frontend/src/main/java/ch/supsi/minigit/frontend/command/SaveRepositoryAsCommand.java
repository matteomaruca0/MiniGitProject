package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class SaveRepositoryAsCommand implements Command{
    private RepositoryEventController receiver;
    private String repositoryName;

    public SaveRepositoryAsCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    public void setRepositoryName(String repositoryName) {
        this.repositoryName = repositoryName;
    }

    @Override
    public void execute() {
        receiver.requestSaveRepositoryAs(repositoryName);
    }
}
