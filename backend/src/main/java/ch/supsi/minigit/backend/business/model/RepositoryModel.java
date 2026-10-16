package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.RepositoryDataAccess;

import java.util.Optional;

// Keep Repo data
public class RepositoryModel implements RepositoryBusinessInterface {

    private static RepositoryModel myself;

    private Repository currentRepository;

    //Da vedere se è ok
    private final RepositoryDataAccessInterface repositoryDataAccess;

    // allows tests to use a mocked data access
    protected RepositoryModel(RepositoryDataAccessInterface repositoryDataAccess) {
        this.repositoryDataAccess = repositoryDataAccess;
    }

    // the single repository model, shared by the repository controller and the command handler
    public static RepositoryModel getInstance(){
        if (myself == null) {
            // the persistence is read only at startup: a change of the preferences is applied at the next start (cold reload)
            myself = new RepositoryModel(new RepositoryDataAccess(PreferencesModel.getInstance().getPersistence()));
        }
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

    @Override
    public Optional<String> getCurrentRepositoryName() {
        return Optional.ofNullable(this.currentRepository).map(Repository::getNameRepo);
    }

    @Override
    public Optional<String> getCurrentBranchName() {
        return Optional.ofNullable(this.currentRepository)
                .map(Repository::getCurrentBranch)
                .map(Branch::getNameBranch);
    }
}
