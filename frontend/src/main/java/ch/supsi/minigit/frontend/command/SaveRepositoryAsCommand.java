package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class SaveRepositoryAsCommand implements Command{
    private RepositoryEventController receiver;
    private String repositoryName;
    private boolean overwrite;

    public SaveRepositoryAsCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    public void setRepositoryName(String repositoryName) {
        this.repositoryName = repositoryName;
    }

    // true if the user has confirmed to replace the repository already saved with that name
    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }

    @Override
    public void execute() {
        receiver.saveRepositoryAs(repositoryName, overwrite);
    }
}
