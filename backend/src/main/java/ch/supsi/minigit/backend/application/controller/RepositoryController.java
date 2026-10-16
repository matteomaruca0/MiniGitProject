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
    public boolean newRepository(String nameRepo){
        return this.repositoryModel.newRepository(nameRepo);
    }

    @Override
    public boolean saveRepository(){
        return this.repositoryModel.saveRepository();
    }

    @Override
    public boolean isOpenRepo() {
        return repositoryModel.getCurrentRepository() != null;
    }
    @Override
    public Optional<String> getCurrentRepositoryName() {
        return this.repositoryModel.getCurrentRepositoryName();
    }

    @Override
    public Optional<String> getCurrentBranchName() {
        return this.repositoryModel.getCurrentBranchName();
    }

}
