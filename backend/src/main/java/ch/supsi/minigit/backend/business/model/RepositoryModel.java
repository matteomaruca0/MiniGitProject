package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;

// Keep Repo data
public class RepositoryModel implements RepositoryBusinessInterface {

    private static RepositoryModel myself;

    private Repository currentRepository;

    protected RepositoryModel() {

    }

    public static RepositoryModel getInstance(){
        if (myself == null)
            myself = new RepositoryModel();
        return myself;
    }

    @Override
    public void setCurrentRepository(Repository currentRepository) {
        this.currentRepository = currentRepository;
    }

    @Override
    public Repository getCurrentRepository() {
        return currentRepository;
    }

    @Override
    public void newRepository(String nameRepository) {
        if (this.currentRepository != null)
            System.out.println("Repo già aperta"); //TODO da cambiare
        else {
            this.currentRepository = new Repository(nameRepository); //Use right constructor to create the repo
        }
    }

    @Override
    public void saveRepository() {

    }
}
