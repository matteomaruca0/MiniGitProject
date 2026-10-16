package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryControllerInterface;
import ch.supsi.minigit.backend.business.model.RepositoryModel;

import java.util.Optional;

public class RepositoryController implements RepositoryControllerInterface {
    private static RepositoryController myself;

    private final RepositoryBusinessInterface repositoryModel;
    protected RepositoryController() {
        repositoryModel = RepositoryModel.getInstance();
    }

    public static RepositoryController getInstance(){
        if (myself == null)
            myself = new RepositoryController();
        return myself;
    }

    //Method to create a new Repo
    @Override
    public void newRepository(String nameRepo){
        this.repositoryModel.newRepository(nameRepo);
    }

    @Override
    public void saveRepository(){ this.repositoryModel.saveRepository(); }

    @Override
    public Optional<String> getCurrentRepositoryName() {
        return this.repositoryModel.getCurrentRepositoryName();
    }

    @Override
    public Optional<String> getCurrentBranchName() {
        return this.repositoryModel.getCurrentBranchName();
    }

}
