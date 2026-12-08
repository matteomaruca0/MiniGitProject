package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryPersistenceBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import ch.supsi.minigit.backend.business.exceptions.RepositoryAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.RepositoryNeverSavedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositoryControllerTest {

    // the models are mocked: no repository is saved
    private RepositoryBusinessInterface repositoryModel;
    private RepositoryPersistenceBusinessInterface repositoryService;

    private RepositoryController controller;

    @BeforeEach
    void setUp() {
        this.repositoryModel = mock(RepositoryBusinessInterface.class);
        this.repositoryService = mock(RepositoryPersistenceBusinessInterface.class);
        when(this.repositoryModel.getCurrentRepositoryName()).thenReturn(Optional.of("test-repository"));

        TranslationsBusinessInterface translationsModel = mock(TranslationsBusinessInterface.class);
        when(translationsModel.translate("repository.new.created")).thenReturn("created");
        when(translationsModel.translate("repository.error.alreadyOpen")).thenReturn("already open");
        when(translationsModel.translate("repository.save")).thenReturn("saved");
        when(translationsModel.translate("repository.load")).thenReturn("opened");
        when(translationsModel.translate(any(NoRepositoryOpenException.class))).thenReturn("not open");
        when(translationsModel.translate(any(PersistenceException.class))).thenReturn("persistence error");
        when(translationsModel.translate(any(RepositoryNeverSavedException.class))).thenReturn("never saved");
        when(translationsModel.translate(any(RepositoryAlreadyExistsException.class))).thenReturn("already exists");

        this.controller = new RepositoryController(this.repositoryModel, this.repositoryService, translationsModel);
    }

    @Test
    void theFeedbackSaysThatTheRepositoryHasBeenCreated() {
        when(this.repositoryModel.newRepository()).thenReturn(true);

        assertEquals(info("created"), this.controller.newRepository());
    }

    @Test
    void theFeedbackSaysThatARepositoryIsAlreadyOpen() {
        when(this.repositoryModel.newRepository()).thenReturn(false);

        assertEquals(error("already open"), this.controller.newRepository());
    }

    @Test
    void theFeedbackSaysThatTheRepositoryHasBeenSaved() {
        assertEquals(info("saved"), this.controller.saveRepository());

        verify(this.repositoryService).save();
    }

    @Test
    void theFeedbackSaysThatTheRepositoryHasNeverBeenSaved() {
        doThrow(new RepositoryNeverSavedException()).when(this.repositoryService).save();

        assertEquals(error("never saved"), this.controller.saveRepository());
    }

    @Test
    void savingWithoutAnOpenRepositoryIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new NoRepositoryOpenException()).when(this.repositoryService).save();

        assertEquals(error("not open"), this.controller.saveRepository());
    }

    @Test
    void anErrorOfThePersistenceIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(PersistenceException.saveFailed("minigit", new RuntimeException("connection refused")))
                .when(this.repositoryService).save();

        assertEquals(error("persistence error"), this.controller.saveRepository());
    }

    @Test
    void theFeedbackSaysThatTheRepositoryHasBeenSavedAs() {
        assertEquals(info("saved"), this.controller.saveRepositoryAs("minigit", true));

        verify(this.repositoryService).saveAs("minigit", true);
    }

    @Test
    void theFeedbackSaysThatTheRepositoryAlreadyExists() {
        doThrow(new RepositoryAlreadyExistsException("minigit")).when(this.repositoryService).saveAs("minigit", false);

        assertEquals(error("already exists"), this.controller.saveRepositoryAs("minigit", false));
    }

    @Test
    void theFeedbackSaysThatTheRepositoryHasBeenOpened() {
        assertEquals(info("opened"), this.controller.loadRepository("minigit"));

        verify(this.repositoryService).open("minigit");
    }

    @Test
    void anErrorOfThePersistenceWhileOpeningIsTheFeedback() {
        doThrow(PersistenceException.loadFailed("minigit", new RuntimeException("not found")))
                .when(this.repositoryService).open("minigit");

        assertEquals(error("persistence error"), this.controller.loadRepository("minigit"));
    }

    @Test
    void theSavedRepositoriesAreTheOnesOfTheService() {
        when(this.repositoryService.listSavedRepositories()).thenReturn(List.of("a", "b"));

        assertEquals(List.of("a", "b"), this.controller.listSavedRepositories());
    }

    @Test
    void withAnErrorOfThePersistenceThereAreNoSavedRepositories() {
        when(this.repositoryService.listSavedRepositories())
                .thenThrow(PersistenceException.loadFailed("", new RuntimeException("connection refused")));

        assertEquals(List.of(), this.controller.listSavedRepositories());
    }

    @Test
    void whetherTheRepositoryExistsOrIsSavedIsAskedToTheService() {
        when(this.repositoryService.repositoryExists("minigit")).thenReturn(true);
        when(this.repositoryService.isRepositorySaved()).thenReturn(true);

        assertTrue(this.controller.repositoryExists("minigit"));
        assertTrue(this.controller.isRepositorySaved());
    }

    @Test
    void theFilesAreTheOnesOfTheCurrentBranchOfTheModel() {
        when(this.repositoryModel.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));

        assertEquals(List.of("a.txt", "b.txt"), this.controller.getCurrentBranchFileNames());
    }

    private static FeedbackDTO info(String message) {
        return new FeedbackDTO(List.of(message), FeedbackType.INFO);
    }

    private static FeedbackDTO error(String message) {
        return new FeedbackDTO(List.of(message), FeedbackType.ERROR);
    }
}
