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
import com.google.inject.Inject;

import java.util.List;

public class RepositoryService implements RepositoryPersistenceBusinessInterface {

    private final RepositoryBusinessInterface repositoryModel;
    private final RepositoryDataAccessInterface repositoryDataAccess;

    private Repository savedRepository;
    private String savedLocation;

    @Inject
    protected RepositoryService(RepositoryBusinessInterface repositoryModel, RepositoryDataAccessInterface repositoryDataAccess) {
        this.repositoryModel = repositoryModel;
        this.repositoryDataAccess = repositoryDataAccess;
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
            throw PersistenceException.loadFailed(location, e);
        }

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
