package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryPersistenceBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import ch.supsi.minigit.backend.business.exceptions.RepositoryAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.RepositoryNeverSavedException;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.business.model.PreferencesModel;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.dataaccess.RepositoryDataAccessFactory;

import java.util.List;

// open, save and save as of the open repository (user stories 2 and 3), with the persistence of the preferences
public class RepositoryService implements RepositoryPersistenceBusinessInterface {

    private static RepositoryService myself;

    private final RepositoryBusinessInterface repositoryModel;
    private final RepositoryDataAccessInterface repositoryDataAccess;

    // the repository opened or saved last and its location: "save" saves it there
    private Repository savedRepository;
    private String savedLocation;

    // allows tests to use a mocked model and data access
    protected RepositoryService(RepositoryBusinessInterface repositoryModel, RepositoryDataAccessInterface repositoryDataAccess) {
        this.repositoryModel = repositoryModel;
        this.repositoryDataAccess = repositoryDataAccess;
    }

    private RepositoryService() {
        this(RepositoryModel.getInstance(),
                RepositoryDataAccessFactory.create(PreferencesModel.getInstance().getPersistence()));
    }

    public static RepositoryService getInstance() {
        if (myself == null) {
            myself = new RepositoryService();
        }
        return myself;
    }

    @Override
    public List<String> listSavedRepositories() {
        try {
            return this.repositoryDataAccess.listSaved();
        } catch (Exception e) {
            throw PersistenceException.loadFailed("", e);
        }
    }

    @Override
    public boolean repositoryExists(String location) {
        try {
            return this.repositoryDataAccess.exists(location);
        } catch (Exception e) {
            throw PersistenceException.loadFailed(location, e);
        }
    }

    @Override
    public boolean isRepositorySaved() {
        Repository current = this.repositoryModel.getCurrentRepository();
        return current != null && current == this.savedRepository && this.savedLocation != null;
    }

    @Override
    public void open(String location) {
        Repository loaded;
        try {
            loaded = this.repositoryDataAccess.load(location);
        } catch (Exception e) {
            // the open repository stays open
            throw PersistenceException.loadFailed(location, e);
        }

        // the repository is as it was saved, also if the persistence kept the flag it had before being saved
        loaded.clearUnsavedChanges();
        this.repositoryModel.setCurrentRepository(loaded);
        this.remember(loaded, location);
    }

    @Override
    public void save() {
        this.currentRepository();
        if (!this.isRepositorySaved()) {
            throw new RepositoryNeverSavedException();
        }
        this.saveAt(this.savedLocation);
    }

    @Override
    public void saveAs(String location, boolean overwrite) {
        this.currentRepository();
        if (location == null || location.isBlank()) {
            throw new InvalidNameException(location);
        }
        if (!overwrite && this.repositoryExists(location)) {
            throw new RepositoryAlreadyExistsException(location);
        }
        this.saveAt(location);
    }

    private void saveAt(String location) {
        Repository current = this.currentRepository();
        Repository saved;
        try {
            saved = this.repositoryDataAccess.save(current, location);
        } catch (Exception e) {
            throw PersistenceException.saveFailed(location, e);
        }

        if (saved == null) {
            throw PersistenceException.saveFailed(location, null);
        }

        // the database saves a copy (save as) or a merged repository: the saved one becomes the open one
        saved.clearUnsavedChanges();
        current.clearUnsavedChanges();
        this.repositoryModel.setCurrentRepository(saved);
        this.remember(saved, location);
    }

    private void remember(Repository repository, String location) {
        this.savedRepository = repository;
        this.savedLocation = location;
    }

    private Repository currentRepository() {
        Repository current = this.repositoryModel.getCurrentRepository();
        if (current == null) {
            throw new NoRepositoryOpenException();
        }
        return current;
    }
}
