package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class MiniGitModelTest {

    // the backend is mocked: the preferences file of the user is never touched
    private MiniGitControllerFacadeInterface backend;

    private MiniGitModel model;

    @BeforeEach
    void setUp() {
        this.backend = mock(MiniGitControllerFacadeInterface.class);
        when(this.backend.getLanguage()).thenReturn("en-US");
        when(this.backend.getPersistence()).thenReturn("filesystem");
        when(this.backend.translate("preferences.saved")).thenReturn("saved");
        when(this.backend.translate("preferences.unchanged")).thenReturn("unchanged");
        when(this.backend.executeCommand(anyString(), eq(Client.GUI))).thenReturn(CommandResult.none());

        this.model = new MiniGitModel(this.backend);
    }

    @Test
    void anExecutedCommandBecomesTheCurrentOne() {
        this.model.executeCommand("branch -l");

        assertEquals("branch -l", this.model.getCurrentCommand());
    }

    @Test
    void commandsAreExecutedByTheBackendAsGuiCommands() {
        this.model.executeCommand("checkout -b dev");

        verify(this.backend).executeCommand("checkout -b dev", Client.GUI);
    }

    @Test
    void aSuccessfulCommandGivesNoFeedback() {
        this.model.executeCommand("touch a.txt");

        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void theOutputOfACommandIsShownAsFeedback() {
        when(this.backend.executeCommand("push", Client.GUI)).thenReturn(CommandResult.of("push: command not found"));
        when(this.backend.executeCommand("help", Client.GUI)).thenReturn(CommandResult.of(List.of("clear", "help")));

        this.model.executeCommand("push");
        this.model.executeCommand("help");

        assertEquals(List.of("push: command not found", "clear", "help"), this.model.getFeedbackMessages());
    }

    @Test
    void clearRemovesAllTheFeedback() {
        when(this.backend.executeCommand("clear", Client.GUI)).thenReturn(CommandResult.clearOutput());
        this.model.savePreferences("en-US", "filesystem");

        this.model.executeCommand("clear");

        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void thereIsNoFeedbackAtStart() {
        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void preferencesAreReadFromTheBackend() {
        when(this.backend.getSupportedLanguages()).thenReturn(List.of("en-US", "it-CH"));
        when(this.backend.getSupportedPersistences()).thenReturn(List.of("filesystem", "database"));

        assertEquals("en-US", this.model.getLanguage());
        assertEquals("filesystem", this.model.getPersistence());
        assertEquals(List.of("en-US", "it-CH"), this.model.getSupportedLanguages());
        assertEquals(List.of("filesystem", "database"), this.model.getSupportedPersistences());
    }

    @Test
    void changedPreferencesAreSavedAndTheFeedbackSaysTheyAreAppliedAfterARestart() {
        this.model.savePreferences("it-CH", "database");

        verify(this.backend).setLanguage("it-CH");
        verify(this.backend).setPersistence("database");
        assertEquals(List.of("saved"), this.model.getFeedbackMessages());
    }

    @Test
    void onlyTheChangedPreferenceIsSaved() {
        this.model.savePreferences("en-US", "database");

        verify(this.backend, never()).setLanguage(anyString());
        verify(this.backend).setPersistence("database");
        assertEquals(List.of("saved"), this.model.getFeedbackMessages());
    }

    @Test
    void unchangedPreferencesAreNotSaved() {
        this.model.savePreferences("en-US", "filesystem");

        verify(this.backend, never()).setLanguage(anyString());
        verify(this.backend, never()).setPersistence(anyString());
        assertEquals(List.of("unchanged"), this.model.getFeedbackMessages());
    }

    @Test
    void aSaveErrorIsShownAsFeedback() {
        PreferencesException error = new PreferencesException("preferences.error.fileWrite", "preferences.properties");
        doThrow(error).when(this.backend).setLanguage("it-CH");
        when(this.backend.translate(error)).thenReturn("write error");

        this.model.savePreferences("it-CH", "database");

        // the persistence is not saved after the error and no success message is given
        verify(this.backend, never()).setPersistence(anyString());
        assertEquals(List.of("write error"), this.model.getFeedbackMessages());
    }

    @Test
    void feedbackMessagesAreKeptInOrder() {
        this.model.savePreferences("en-US", "filesystem");
        this.model.savePreferences("it-CH", "filesystem");

        assertEquals(List.of("unchanged", "saved"), this.model.getFeedbackMessages());
    }

    @Test
    void feedbackMessagesCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> this.model.getFeedbackMessages().add("message"));
    }
}
