package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.exceptions.FileAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FileControllerTest {

    // the models are mocked: no repository is needed
    private FileBusinessInterface fileService;

    private FileController controller;

    @BeforeEach
    void setUp() {
        this.fileService = mock(FileBusinessInterface.class);

        TranslationsBusinessInterface translationsModel = mock(TranslationsBusinessInterface.class);
        when(translationsModel.translate("file.new.created", "a.txt")).thenReturn("created");
        when(translationsModel.translate(any(FileAlreadyExistsException.class))).thenReturn("already exists");
        when(translationsModel.translate(any(InvalidNameException.class))).thenReturn("invalid name");
        when(translationsModel.translate(any(NoRepositoryOpenException.class))).thenReturn("not open");
        when(translationsModel.translate(any(FileNotFoundException.class))).thenReturn("not found");
        when(translationsModel.translate("file.saved", "a.txt")).thenReturn("saved");
        when(translationsModel.translate("file.reset", "a.txt")).thenReturn("reset");
        when(translationsModel.translate("file.deleted", "a.txt")).thenReturn("deleted");

        this.controller = new FileController(this.fileService, translationsModel);
    }

    @Test
    void theFeedbackSaysThatTheFileHasBeenCreated() {
        assertEquals("created", this.controller.addFiles("a.txt"));

        verify(this.fileService).addFiles("a.txt");
    }

    @Test
    void aFileWithTheSameNameIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new FileAlreadyExistsException("a.txt")).when(this.fileService).addFiles("a.txt");

        assertEquals("already exists", this.controller.addFiles("a.txt"));
    }

    @Test
    void anInvalidNameIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new InvalidNameException(" ")).when(this.fileService).addFiles(" ");

        assertEquals("invalid name", this.controller.addFiles(" "));
    }

    @Test
    void creatingAFileWithoutAnOpenRepositoryIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new NoRepositoryOpenException()).when(this.fileService).addFiles("a.txt");

        assertEquals("not open", this.controller.addFiles("a.txt"));
    }

    @Test
    void theFeedbackSaysThatTheFileHasBeenSaved() {
        assertEquals("saved", this.controller.saveFile("a.txt", "hello"));

        verify(this.fileService).saveFileContent(new SaveFileRequest("a.txt", "hello"));
    }

    @Test
    void savingAMissingFileIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new FileNotFoundException("a.txt")).when(this.fileService).saveFileContent(new SaveFileRequest("a.txt", "hello"));

        assertEquals("not found", this.controller.saveFile("a.txt", "hello"));
    }

    @Test
    void savingWithoutAnOpenRepositoryIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new NoRepositoryOpenException()).when(this.fileService).saveFileContent(new SaveFileRequest("a.txt", "hello"));

        assertEquals("not open", this.controller.saveFile("a.txt", "hello"));
    }

    @Test
    void theFeedbackSaysThatTheFileHasBeenReset() {
        assertEquals("reset", this.controller.resetFile("a.txt"));

        verify(this.fileService).resetFileContent("a.txt");
    }

    @Test
    void resettingAMissingFileIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new FileNotFoundException("a.txt")).when(this.fileService).resetFileContent("a.txt");

        assertEquals("not found", this.controller.resetFile("a.txt"));
    }

    @Test
    void theFeedbackSaysThatTheFileHasBeenDeleted() {
        assertEquals("deleted", this.controller.removeFiles("a.txt"));

        verify(this.fileService).removeFiles("a.txt");
    }

    @Test
    void deletingAMissingFileIsTheFeedbackInsteadOfBeingThrown() {
        doThrow(new FileNotFoundException("a.txt")).when(this.fileService).removeFiles("a.txt");

        assertEquals("not found", this.controller.removeFiles("a.txt"));
    }
}
