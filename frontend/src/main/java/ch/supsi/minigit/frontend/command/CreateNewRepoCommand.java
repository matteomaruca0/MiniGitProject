package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class CreateNewRepoCommand implements Command{

    private RepositoryEventController receiver;
    private String nameRepository;

    public CreateNewRepoCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    public void setNameRepository(String nameRepository){
        this.nameRepository = nameRepository;
    }

    @Override
    public void execute() {
        receiver.createNewRepository(this.nameRepository);
    }
}
