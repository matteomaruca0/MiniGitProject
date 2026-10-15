package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryControllerInterface;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;

public class RepositoryController implements RepositoryControllerInterface {
    private static RepositoryController myself;

    private final RepositoryBusinessInterface repositoryModel;
    protected RepositoryController() {
        repositoryModel = RepositoryModel.getInstance();
    }

    public RepositoryController(RepositoryDataAccessInterface repositoryDataAccess) {
        repositoryModel = RepositoryModel.getInstance(repositoryDataAccess);
    }

    public static RepositoryController getInstance(){
        if (myself == null)
            myself = new RepositoryController();
        return myself;
    }

    public static RepositoryController getInstance(RepositoryDataAccessInterface repositoryDataAccess){
        myself = new RepositoryController(repositoryDataAccess);
        return myself;
    }

    //Method to create a new Repo
    @Override
    public void newRepository(String nameRepo){
        this.repositoryModel.newRepository(nameRepo);
    }

    @Override
    public void saveRepository(){ this.repositoryModel.saveRepository(); }

}
