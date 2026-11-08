package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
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
    public void commit(String message) {
        if (this.currentRepository == null) {
            throw new NoRepositoryOpenException();
        }

        Branch currentBranch = this.currentRepository.getCurrentBranch();
        if (currentBranch == null) {
            throw new BranchNotFoundException(this.currentRepository.getCurrentBranchName());
        }

        this.currentRepository.setLastCommitMessage(message);

        for (File file : currentBranch.getFiles()) {
            file.setCommittedContent(file.getContentFile());
        }

        currentBranch.getDeletedFiles().clear();
    }

    @Override
    public boolean saveRepositoryAs(String repositoryName, String commitMessage) {
        if (this.currentRepository == null)
            throw new NoRepositoryOpenException();

        String previousName = this.currentRepository.getNameRepo();
        this.commit(commitMessage);

        try {
            Repository saved = this.repositoryDataAccess.saveAs(this.currentRepository, repositoryName);
            if (saved != null) {
                this.currentRepository.clearUnsavedChanges();
                this.currentRepository = saved;
            }

            return saved != null;
        } catch (Exception e){
            this.currentRepository.setName(previousName);
            throw PersistenceException.saveFailed(repositoryName, e);
        }
    }

    @Override
    public boolean newRepository() {
        if (this.currentRepository != null) {
            return false;
        } else {
            this.currentRepository = new Repository(null);
            // a new repository is not saved (user story 1): quitting without saving it loses it
            this.currentRepository.markUnsavedChanges();
            return true;
        }
    }

    @Override
    public boolean saveRepository(String commitMessage) {
        if (this.currentRepository == null)
            throw new NoRepositoryOpenException();

        this.commit(commitMessage);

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
            // the repository is as it was saved, also if the persistence kept the flag it had before being saved
            this.currentRepository.clearUnsavedChanges();
            return true;
        } catch (Exception e){
            throw PersistenceException.loadFailed(repositoryInfo, e);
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

    @Override
    public List<String> getCurrentBranchFileNames() {
        return Optional.ofNullable(this.currentRepository)
                .map(Repository::getCurrentBranch)
                .map(branch -> branch.getFiles().stream()
                        .map(File::getNameFile)
                        .sorted()
                        .toList())
                .orElse(List.of());
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.currentRepository != null && this.currentRepository.hasUnsavedChanges();
    }
}
