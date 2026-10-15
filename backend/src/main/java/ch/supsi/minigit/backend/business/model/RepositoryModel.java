package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.RepositoryDataAccess;

// Keep Repo data
public class RepositoryModel implements RepositoryBusinessInterface {

    private static RepositoryModel myself;

    private Repository currentRepository;

    //Da vedere se è ok
    private final RepositoryDataAccessInterface repositoryDataAccess;

    protected RepositoryModel() {
        repositoryDataAccess = RepositoryDataAccess.getInstance();
    }

    public RepositoryModel(RepositoryDataAccessInterface repositoryDataAccess) {
        this.repositoryDataAccess = repositoryDataAccess;
    }

    public static RepositoryModel getInstance(){
        if (myself == null)
            myself = new RepositoryModel();
        return myself;
    }

    public static RepositoryModel getInstance(RepositoryDataAccessInterface repositoryDataAccess){
        myself = new RepositoryModel(repositoryDataAccess);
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
        if (this.currentRepository != null) {
            System.out.println("Repo già aperta"); //TODO da cambiare
        } else {
            this.currentRepository = new Repository(nameRepository); //Use right constructor to create the repo
        }
    }

    @Override
    public void saveRepository() {
        if (this.currentRepository == null)
            throw new NoRepositoryOpenException();

        try {
            this.repositoryDataAccess.save(this.currentRepository);
        } catch (Exception e) {
            throw PersistenceException.saveFailed(this.currentRepository.getNameRepo(), e);
        }
    }
}
