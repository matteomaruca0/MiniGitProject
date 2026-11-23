package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import ch.supsi.minigit.backend.business.exceptions.RepositoryAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.RepositoryNeverSavedException;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class RepositoryServiceTest {

    // the data access is mocked: nothing is saved
    private RepositoryDataAccessInterface dataAccess;
    private InMemoryRepositoryModel model;
    private RepositoryService service;

    @BeforeEach
    void setUp() throws Exception {
        this.dataAccess = mock(RepositoryDataAccessInterface.class);
        // the file system saves the same repository
        when(this.dataAccess.save(any(Repository.class), anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        this.model = new InMemoryRepositoryModel();
        this.service = new RepositoryService(this.model, this.dataAccess);
    }

    private Repository openNewRepository() {
        Repository repository = new Repository(null);
        repository.markUnsavedChanges();
        this.model.setCurrentRepository(repository);
        return repository;
    }

    // OPEN

    @Test
    void openingReplacesTheOpenRepositoryWithoutUnsavedChanges() throws Exception {
        openNewRepository();
        Repository saved = new Repository("saved");
        saved.markUnsavedChanges();
        when(this.dataAccess.load("saved")).thenReturn(saved);

        this.service.open("saved");

        assertSame(saved, this.model.getCurrentRepository());
        assertFalse(this.model.hasUnsavedChanges());
        assertTrue(this.service.isRepositorySaved());
    }

    @Test
    void ifTheRepositoryCannotBeOpenedTheOpenOneStaysOpen() throws Exception {
        Repository open = openNewRepository();
        when(this.dataAccess.load("missing")).thenThrow(new java.util.NoSuchElementException());

        assertThrows(PersistenceException.class, () -> this.service.open("missing"));
        assertSame(open, this.model.getCurrentRepository());
    }

    // SAVE

    @Test
    void savingWithoutAnOpenRepositoryIsNotPossible() {
        assertThrows(NoRepositoryOpenException.class, () -> this.service.save());
        assertThrows(NoRepositoryOpenException.class, () -> this.service.saveAs("repo", false));
    }

    @Test
    void aRepositoryNeverSavedNeedsSaveAs() throws Exception {
        openNewRepository();

        assertFalse(this.service.isRepositorySaved());
        assertThrows(RepositoryNeverSavedException.class, () -> this.service.save());
        verify(this.dataAccess, never()).save(any(), anyString());
    }

    @Test
    void savingSavesWhereTheRepositoryWasSavedAsAndClearsTheUnsavedChanges() throws Exception {
        Repository repository = openNewRepository();
        this.service.saveAs("repo", false);
        assertFalse(this.model.hasUnsavedChanges());

        repository.markUnsavedChanges();
        this.service.save();

        verify(this.dataAccess, times(2)).save(repository, "repo");
        assertFalse(this.model.hasUnsavedChanges());
    }

    @Test
    void savingSavesWhereTheRepositoryWasOpened() throws Exception {
        Repository saved = new Repository("saved");
        when(this.dataAccess.load("saved")).thenReturn(saved);
        this.service.open("saved");

        this.service.save();

        verify(this.dataAccess).save(saved, "saved");
    }

    @Test
    void theSavedRepositoryBecomesTheOpenOne() throws Exception {
        openNewRepository();
        Repository copy = new Repository("repo");
        when(this.dataAccess.save(any(Repository.class), eq("repo"))).thenReturn(copy);

        this.service.saveAs("repo", false);

        assertSame(copy, this.model.getCurrentRepository());
        assertTrue(this.service.isRepositorySaved());
    }

    @Test
    void aNewRepositoryIsNotSavedAlsoAfterSavingAnotherOne() {
        openNewRepository();
        this.service.saveAs("repo", false);

        openNewRepository();

        assertFalse(this.service.isRepositorySaved());
    }

    @Test
    void anErrorOfThePersistenceKeepsTheUnsavedChanges() throws Exception {
        openNewRepository();
        when(this.dataAccess.save(any(Repository.class), eq("repo"))).thenThrow(new java.io.IOException("disk full"));

        assertThrows(PersistenceException.class, () -> this.service.saveAs("repo", false));
        assertTrue(this.model.hasUnsavedChanges());
        assertFalse(this.service.isRepositorySaved());
    }

    // SAVE AS

    @Test
    void saveAsDoesNotOverwriteAnExistingRepositoryWithoutConfirmation() throws Exception {
        openNewRepository();
        when(this.dataAccess.exists("repo")).thenReturn(true);

        assertThrows(RepositoryAlreadyExistsException.class, () -> this.service.saveAs("repo", false));
        verify(this.dataAccess, never()).save(any(), anyString());
        assertTrue(this.model.hasUnsavedChanges());
    }

    @Test
    void saveAsOverwritesAnExistingRepositoryIfConfirmed() throws Exception {
        Repository repository = openNewRepository();
        when(this.dataAccess.exists("repo")).thenReturn(true);

        this.service.saveAs("repo", true);

        verify(this.dataAccess).save(repository, "repo");
        assertFalse(this.model.hasUnsavedChanges());
    }

    @Test
    void saveAsNeedsAName() {
        openNewRepository();

        assertThrows(InvalidNameException.class, () -> this.service.saveAs(" ", false));
    }

    // LIST

    @Test
    void theSavedRepositoriesAreTheOnesOfThePersistence() throws Exception {
        when(this.dataAccess.listSaved()).thenReturn(List.of("a", "b"));

        assertEquals(List.of("a", "b"), this.service.listSavedRepositories());
    }

    @Test
    void whetherARepositoryExistsIsAskedToThePersistence() throws Exception {
        when(this.dataAccess.exists("repo")).thenReturn(true);

        assertTrue(this.service.repositoryExists("repo"));
        assertFalse(this.service.repositoryExists("other"));
    }

    // the open repository, like RepositoryModel but without its singleton
    private static class InMemoryRepositoryModel implements RepositoryBusinessInterface {
        private Repository current;

        @Override
        public void setCurrentRepository(Repository currentRepository) {
            this.current = currentRepository;
        }

        @Override
        public Repository getCurrentRepository() {
            return this.current;
        }

        @Override
        public boolean newRepository() {
            return false;
        }

        @Override
        public Optional<String> getCurrentRepositoryName() {
            return Optional.ofNullable(this.current).map(Repository::getNameRepo);
        }

        @Override
        public Optional<String> getCurrentBranchName() {
            return Optional.empty();
        }

        @Override
        public List<String> getCurrentBranchFileNames() {
            return List.of();
        }

        @Override
        public boolean hasUnsavedChanges() {
            return this.current != null && this.current.hasUnsavedChanges();
        }
    }
}
