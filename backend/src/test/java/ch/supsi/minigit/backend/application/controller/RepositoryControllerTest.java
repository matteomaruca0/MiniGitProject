package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositoryControllerTest {

    // the models are mocked: no repository is saved
    private RepositoryBusinessInterface repositoryModel;

    private RepositoryController controller;

    @BeforeEach
    void setUp() {
        this.repositoryModel = mock(RepositoryBusinessInterface.class);
        when(this.repositoryModel.getCurrentRepositoryName()).thenReturn(Optional.of("test-repository"));

        TranslationsBusinessInterface translationsModel = mock(TranslationsBusinessInterface.class);
        when(translationsModel.translate("repository.new.created")).thenReturn("created");
        when(translationsModel.translate("repository.error.alreadyOpen")).thenReturn("already open");
        when(translationsModel.translate("repository.save")).thenReturn("saved");
        when(translationsModel.translate("persistence.error.save", "test-repository")).thenReturn("not saved");
        when(translationsModel.translate(any(NoRepositoryOpenException.class))).thenReturn("not open");
        when(translationsModel.translate(any(PersistenceException.class))).thenReturn("persistence error");

        this.controller = new RepositoryController(this.repositoryModel, translationsModel);
    }

    @Test
    void theFeedbackSaysThatTheRepositoryHasBeenCreated() {
        when(this.repositoryModel.newRepository()).thenReturn(true);

        assertEquals("created", this.controller.newRepository());
    }

    @Test
    void theFeedbackSaysThatARepositoryIsAlreadyOpen() {
        when(this.repositoryModel.newRepository()).thenReturn(false);

        assertEquals("already open", this.controller.newRepository());
    }

    @Test
    void theFeedbackSaysThatTheRepositoryHasBeenSaved() {
        when(this.repositoryModel.saveRepository("")).thenReturn(true);

        assertEquals("saved", this.controller.saveRepository(""));
    }

    @Test
    void theFeedbackSaysThatThePersistenceHasNotSavedTheRepository() {
        when(this.repositoryModel.saveRepository("")).thenReturn(false);

        assertEquals("not saved", this.controller.saveRepository(""));
    }

    @Test
    void savingWithoutAnOpenRepositoryIsTheFeedbackInsteadOfBeingThrown() {
        when(this.repositoryModel.saveRepository("")).thenThrow(new NoRepositoryOpenException());

        assertEquals("not open", this.controller.saveRepository(""));
    }

    @Test
    void anErrorOfThePersistenceIsTheFeedbackInsteadOfBeingThrown() {
        when(this.repositoryModel.saveRepository(""))
                .thenThrow(PersistenceException.saveFailed("minigit", new RuntimeException("connection refused")));

        assertEquals("persistence error", this.controller.saveRepository(""));
    }

    @Test
    void theFilesAreTheOnesOfTheCurrentBranchOfTheModel() {
        when(this.repositoryModel.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));

        assertEquals(List.of("a.txt", "b.txt"), this.controller.getCurrentBranchFileNames());
    }
}
