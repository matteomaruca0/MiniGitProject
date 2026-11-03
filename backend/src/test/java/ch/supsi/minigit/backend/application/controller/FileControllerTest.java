package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.FileAlreadyExistsException;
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
}
