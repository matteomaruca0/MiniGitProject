package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.RepositoryDataAccessFactory;

import java.util.List;
import java.util.Optional;

// Keep Repo data
public class RepositoryModel implements RepositoryBusinessInterface {

    private static RepositoryModel myself;

    private Repository currentRepository;
    private String destination;

    private final PreferencesBusinessInterface preferencesModel;
    private final RepositoryDataAccessInterface repositoryDataAccess;


    protected RepositoryModel() {
        preferencesModel = PreferencesModel.getInstance();
        repositoryDataAccess = RepositoryDataAccessFactory.create(preferencesModel.getPersistence());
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
    public boolean saveRepositoryAs(String repositoryName) {
        if (this.currentRepository == null)
            throw new NoRepositoryOpenException();

        String previousName = this.currentRepository.getNameRepo();

        try {
            Repository saved = this.repositoryDataAccess.saveAs(this.currentRepository, repositoryName);
            if (saved != null) {
                this.currentRepository.clearUnsavedChanges();
                this.currentRepository = saved;
            }

            return saved != null;
        } catch (Exception e){
            this.currentRepository.setName(previousName);
            throw PersistenceException.saveFailed(this.currentRepository.getNameRepo(), e);
        }
    }

    @Override
    public boolean newRepository() {
        if (this.currentRepository != null) {
            return false;
        } else {
            this.currentRepository = new Repository(null);
            return true;
        }
    }

    @Override
    public boolean saveRepository() {
        if (this.currentRepository == null)
            throw new NoRepositoryOpenException();

        try {
            if (this.currentRepository.getNameRepo() != null
                    && !this.currentRepository.getNameRepo().isBlank()) {
                Repository saved = this.repositoryDataAccess.save(this.currentRepository);
                if (saved != null) {
                    this.currentRepository.clearUnsavedChanges();
                    this.currentRepository = saved;
                }
                return saved != null;
            }
        } catch (Exception e) {
            throw PersistenceException.saveFailed(this.currentRepository.getNameRepo(), e);
        }
        return false;
    }

    @Override
    public boolean loadRepository(String repositoryInfo) {
        try {
            this.currentRepository = this.repositoryDataAccess.load(repositoryInfo);
            return true;
        } catch (Exception e){
            throw PersistenceException.loadFailed(repositoryInfo, e);
        }
    }

    @Override
    public List<String> listRepositories() {
        try {
            return this.repositoryDataAccess.listNames();
        } catch (Exception e) {
            return List.of();
        }
    }

    //Getter of the repository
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
