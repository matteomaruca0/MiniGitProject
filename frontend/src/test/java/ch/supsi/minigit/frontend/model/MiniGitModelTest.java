package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.interfaces.CommandResultInterface;
import ch.supsi.minigit.backend.application.interfaces.CommandAction;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.frontend.version.ClientVersionInfoInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class MiniGitModelTest {

    // the backend is mocked through the interface of its facade: the preferences file of the user is never touched
    private MiniGitControllerFacadeInterface backend;

    private MiniGitModel model;

    // a result of the backend, as the frontend sees it
    private record Result(CommandAction action, List<String> output) implements CommandResultInterface {}

    private static CommandResultInterface output(String... lines) {
        return new Result(CommandAction.NONE, List.of(lines));
    }

    @BeforeEach
    void setUp() {
        this.backend = mock(MiniGitControllerFacadeInterface.class);
        when(this.backend.getLanguage()).thenReturn("en-US");
        when(this.backend.getPersistence()).thenReturn("filesystem");
        when(this.backend.executeGuiCommand(anyString())).thenReturn(output());
        when(this.backend.executeCliCommand(anyString())).thenReturn(output());

        this.model = new MiniGitModel(this.backend);
    }

    @Test
    void anExecutedCommandBecomesTheCurrentOne() {
        this.model.executeCommand("branch -l");

        assertEquals("branch -l", this.model.getCurrentCommand());
    }

    @Test
    void theCommandsOfTheGuiCommandLineAreExecutedByTheBackendAsGuiCommands() {
        this.model.executeCommand("checkout -b dev");

        verify(this.backend).executeGuiCommand("checkout -b dev");
        verify(this.backend, never()).executeCliCommand(anyString());
    }

    @Test
    void theCommandsOfTheCliAreExecutedByTheBackendAsCliCommands() {
        this.model.executeCliCommand("ls a.txt");

        verify(this.backend).executeCliCommand("ls a.txt");
        verify(this.backend, never()).executeGuiCommand(anyString());
        assertEquals("ls a.txt", this.model.getCurrentCommand());
    }

    @Test
    void thereIsNoCommandOutputAtStart() {
        assertTrue(this.model.getCurrentCommandOutput().isEmpty());
        assertFalse(this.model.hasClearedOutput());
    }

    @Test
    void theCommandOutputIsTheOneOfTheCurrentCommandOnly() {
        when(this.backend.executeCliCommand("push")).thenReturn(output("push: command not found"));
        when(this.backend.executeCliCommand("branch -l")).thenReturn(output("main", "dev"));

        this.model.executeCliCommand("push");
        this.model.executeCliCommand("branch -l");

        assertEquals(List.of("main", "dev"), this.model.getCurrentCommandOutput());
    }

    @Test
    void onlyClearClearsTheOutput() {
        when(this.backend.executeCliCommand("clear")).thenReturn(new Result(CommandAction.CLEAR_OUTPUT, List.of()));

        this.model.executeCliCommand("clear");
        assertTrue(this.model.hasClearedOutput());

        this.model.executeCliCommand("touch a.txt");
        assertFalse(this.model.hasClearedOutput());
    }

    @Test
    void onlyPreferencesRequestsThePreferences() {
        when(this.backend.executeCliCommand("preferences")).thenReturn(new Result(CommandAction.OPEN_PREFERENCES, List.of()));
        assertFalse(this.model.hasRequestedPreferences());

        this.model.executeCliCommand("preferences");
        assertTrue(this.model.hasRequestedPreferences());

        this.model.executeCliCommand("touch a.txt");
        assertFalse(this.model.hasRequestedPreferences());
    }

    @Test
    void theRepositoryAndTheBranchAreReadFromTheBackend() {
        when(this.backend.getCurrentRepositoryName()).thenReturn(Optional.of("minigit"));
        when(this.backend.getCurrentBranchName()).thenReturn(Optional.of("main"));

        assertEquals(Optional.of("minigit"), this.model.getCurrentRepositoryName());
        assertEquals(Optional.of("main"), this.model.getCurrentBranchName());
    }

    @Test
    void aSuccessfulCommandGivesNoFeedback() {
        this.model.executeCommand("touch a.txt");

        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void theOutputOfACommandIsShownAsFeedback() {
        when(this.backend.executeGuiCommand("push")).thenReturn(output("push: command not found"));
        when(this.backend.executeGuiCommand("branch -l")).thenReturn(output("main", "dev"));

        this.model.executeCommand("push");
        this.model.executeCommand("branch -l");

        assertEquals(List.of("push: command not found", "main", "dev"), this.model.getFeedbackMessages());
    }

    @Test
    void helpAndAboutRequestTheirDialogWithoutFeedback() {
        when(this.backend.executeGuiCommand("help")).thenReturn(new Result(CommandAction.OPEN_HELP, List.of()));
        when(this.backend.executeGuiCommand("about")).thenReturn(new Result(CommandAction.OPEN_ABOUT, List.of()));

        this.model.executeCommand("help");
        assertTrue(this.model.hasRequestedHelp());
        assertFalse(this.model.hasRequestedAbout());

        this.model.executeCommand("about");
        assertFalse(this.model.hasRequestedHelp());
        assertTrue(this.model.hasRequestedAbout());

        this.model.executeCommand("touch a.txt");
        assertFalse(this.model.hasRequestedHelp());
        assertFalse(this.model.hasRequestedAbout());
        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void quitRequestsToQuitWithoutQuittingYet() {
        when(this.backend.executeCliCommand("quit")).thenReturn(new Result(CommandAction.QUIT, List.of()));

        this.model.executeCliCommand("quit");
        assertTrue(this.model.hasRequestedQuit());
        // the user can still go back if there are unsaved changes: the quit controller decides
        assertFalse(this.model.isQuitting());

        this.model.executeCliCommand("touch a.txt");
        assertFalse(this.model.hasRequestedQuit());
    }

    @Test
    void theApplicationIsQuittingOnceTheUserQuits() {
        assertFalse(this.model.isQuitting());

        this.model.quit();

        assertTrue(this.model.isQuitting());
    }

    @Test
    void theUnsavedChangesAreTheOnesOfTheBackend() {
        when(this.backend.hasUnsavedChanges()).thenReturn(true);
        assertTrue(this.model.hasUnsavedChanges());

        when(this.backend.hasUnsavedChanges()).thenReturn(false);
        assertFalse(this.model.hasUnsavedChanges());
    }

    @Test
    void theHelpIsReadFromTheBackend() {
        when(this.backend.getHelp()).thenReturn(List.of("clear -> Clear the output area"));

        assertEquals(List.of("clear -> Clear the output area"), this.model.getHelp());
    }

    @Test
    void clearRemovesAllTheFeedback() {
        when(this.backend.executeGuiCommand("clear")).thenReturn(new Result(CommandAction.CLEAR_OUTPUT, List.of()));
        when(this.backend.savePreferences("en-US", "filesystem")).thenReturn("unchanged");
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
    void thePreferencesAreSavedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.savePreferences("it-CH", "database")).thenReturn("saved");

        this.model.savePreferences("it-CH", "database");

        verify(this.backend).savePreferences("it-CH", "database");
        assertEquals(List.of("saved"), this.model.getFeedbackMessages());
    }

    // Q&A 7: no repository, no files (and no fake ones)
    @Test
    void thereAreNoFilesWithoutARepository() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of());

        assertEquals(List.of(), this.model.getCurrentBranchFiles());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
    }

    @Test
    void theFilesAreAlwaysTheOnesOfTheBackend() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"), List.of("a.txt", "b.txt"));

        assertEquals(List.of("a.txt"), this.model.getCurrentBranchFiles());
        assertEquals(List.of("a.txt", "b.txt"), this.model.getCurrentBranchFiles());
    }

    @Test
    void theSelectedFileIsKeptInTheModel() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));

        this.model.selectFile("b.txt");
        assertEquals(Optional.of("b.txt"), this.model.getSelectedFile());

        this.model.selectFile(null);
        assertEquals(Optional.empty(), this.model.getSelectedFile());
    }

    // e.g. deleted with rm, or another branch or repository
    @Test
    void aFileThatIsNotInTheCurrentBranchAnymoreIsNotSelected() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"), List.of("b.txt"));

        this.model.selectFile("a.txt");

        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
    }

    @Test
    void theContentOfTheSelectedFileIsReadFromTheBackend() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("b.txt")).thenReturn("hello");

        this.model.selectFile("b.txt");

        assertEquals(Optional.of("hello"), this.model.getSelectedFileContent());
    }

    @Test
    void thereIsNoContentWithoutASelectedFile() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"), List.of());

        this.model.selectFile(null);
        assertEquals(Optional.empty(), this.model.getSelectedFileContent());

        // a file that is not in the current branch anymore is not read
        this.model.selectFile("a.txt");
        assertEquals(Optional.empty(), this.model.getSelectedFileContent());
        verify(this.backend, never()).readContent(anyString());
    }

    @Test
    void onlyTheSelectedFileGoesInEditModeFromItsSavedContent() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("saved");

        this.model.editFile();
        assertEquals(Optional.empty(), this.model.getEditedFile());

        this.model.selectFile("a.txt");
        this.model.editFile();

        assertEquals(Optional.of("a.txt"), this.model.getEditedFile());
        assertEquals(Optional.of("saved"), this.model.getEditedContent());
    }

    @Test
    void thePendingContentIsKeptInTheModelUntilSaved() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("");
        this.model.selectFile("a.txt");

        // the content of a file that is not in edit mode does not change
        this.model.changeEditedContent("ignored");
        assertEquals(Optional.empty(), this.model.getEditedContent());

        this.model.editFile();
        this.model.changeEditedContent("hello");

        assertEquals(Optional.of("hello"), this.model.getEditedContent());
        verify(this.backend, never()).saveFile(anyString(), anyString());
    }

    @Test
    void thePendingContentIsSentToTheBackendWhichKnowsTheFileIsUnsaved() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("");
        this.model.selectFile("a.txt");

        this.model.changeEditedContent("ignored");
        verify(this.backend, never()).changeFileContent(anyString(), anyString());

        this.model.editFile();
        this.model.changeEditedContent("hello");

        verify(this.backend).changeFileContent("a.txt", "hello");
    }

    @Test
    void leavingTheEditModeWithoutSavingNorResettingDiscardsThePendingContentInTheBackendToo() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("saved");
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        this.model.selectFile("b.txt");

        verify(this.backend).resetFileContent("a.txt");
    }

    @Test
    void leavingTheEditModeWithoutPendingEditsDoesNotResetTheFile() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("saved");
        this.model.selectFile("a.txt");
        this.model.editFile();

        this.model.selectFile("b.txt");

        verify(this.backend, never()).resetFileContent(anyString());
    }

    @Test
    void savingSavesThePendingContentThroughTheBackendThenExitsTheEditMode() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("");
        when(this.backend.saveFile("a.txt", "hello")).thenReturn("File 'a.txt' saved");
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("hello");

        this.model.saveFile();

        verify(this.backend).saveFile("a.txt", "hello");
        assertEquals(List.of("File 'a.txt' saved"), this.model.getFeedbackMessages());
        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
    }

    @Test
    void theEditedFileChangedFromItsSavedContentHasUnsavedEdits() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("saved");
        this.model.selectFile("a.txt");
        assertFalse(this.model.hasUnsavedEdits());

        this.model.editFile();
        assertFalse(this.model.hasUnsavedEdits());

        this.model.changeEditedContent("saved!");
        assertTrue(this.model.hasUnsavedEdits());
        assertEquals(Optional.of("a.txt"), this.model.getEditedFile());

        // typing back the saved content
        this.model.changeEditedContent("saved");
        assertFalse(this.model.hasUnsavedEdits());
    }

    @Test
    void aSavedFileHasNoUnsavedEdits() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("");
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("hello");

        this.model.saveFile();

        assertFalse(this.model.hasUnsavedEdits());
    }

    @Test
    void resettingDiscardsThePendingContentThroughTheBackendThenExitsTheEditMode() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("saved");
        when(this.backend.resetFile("a.txt")).thenReturn("File 'a.txt' reset");
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("hello");

        this.model.resetFile();

        verify(this.backend).resetFile("a.txt");
        verify(this.backend, never()).saveFile(anyString(), anyString());
        assertEquals(List.of("File 'a.txt' reset"), this.model.getFeedbackMessages());
        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertFalse(this.model.hasUnsavedEdits());
        assertEquals(Optional.of("saved"), this.model.getSelectedFileContent());
    }

    @Test
    void theSelectedFileIsDeletedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.removeFiles("b.txt")).thenReturn("File 'b.txt' deleted");
        this.model.selectFile("b.txt");

        this.model.deleteFile();

        verify(this.backend).removeFiles("b.txt");
        assertEquals(List.of("File 'b.txt' deleted"), this.model.getFeedbackMessages());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
    }

    @Test
    void deletingTheEditedFileExitsTheEditMode() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("");
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        this.model.deleteFile();

        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals(Optional.empty(), this.model.getEditedContent());
    }

    @Test
    void aFileRemovedByACommandIsNotEditedNorSelectedWhenTouchedAgain() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("saved");
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of());
        this.model.executeCommand("rm a.txt");
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("");
        this.model.executeCommand("touch a.txt");

        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
        assertFalse(this.model.hasUnsavedEdits());
    }

    @Test
    void aCommandKeepsTheEditedFileIfItIsStillInTheCurrentBranch() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn("saved");
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        this.model.executeCommand("touch b.txt");

        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertEquals(Optional.of("pending"), this.model.getEditedContent());
    }

    @Test
    void nothingIsDeletedWithoutASelectedFile() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));

        this.model.deleteFile();

        verify(this.backend, never()).removeFiles(any());
        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void selectingAnotherFileExitsTheEditMode() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        this.model.selectFile("a.txt");
        this.model.editFile();

        this.model.selectFile("b.txt");

        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals(Optional.empty(), this.model.getEditedContent());
    }

    @Test
    void aNewFileIsCreatedByTheBackendAndSelected() {
        when(this.backend.addFiles("a.txt")).thenReturn("File 'a.txt' created");
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        this.model.selectFile("b.txt");

        this.model.createFile("a.txt");

        verify(this.backend).addFiles("a.txt");
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertEquals(List.of("File 'a.txt' created"), this.model.getFeedbackMessages());
    }

    @Test
    void aFileThatIsNotCreatedIsNotSelected() {
        when(this.backend.addFiles("   ")).thenReturn("Invalid name '   '");
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        this.model.selectFile("b.txt");

        this.model.createFile("   ");

        assertEquals(Optional.of("b.txt"), this.model.getSelectedFile());
        assertEquals(List.of("Invalid name '   '"), this.model.getFeedbackMessages());
    }

    @Test
    void theRepositoryIsCreatedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.newRepository()).thenReturn("already open");

        this.model.newRepository();

        verify(this.backend).newRepository();
        assertEquals(List.of("already open"), this.model.getFeedbackMessages());
    }

    @Test
    void theRepositoryIsSavedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.saveRepository("")).thenReturn("not open");

        this.model.saveRepository("");

        verify(this.backend).saveRepository("");
        assertEquals(List.of("not open"), this.model.getFeedbackMessages());
    }

    @Test
    void feedbackMessagesAreKeptInOrder() {
        when(this.backend.savePreferences("en-US", "filesystem")).thenReturn("unchanged");
        when(this.backend.savePreferences("it-CH", "filesystem")).thenReturn("saved");

        this.model.savePreferences("en-US", "filesystem");
        this.model.savePreferences("it-CH", "filesystem");

        assertEquals(List.of("unchanged", "saved"), this.model.getFeedbackMessages());
    }

    @Test
    void feedbackMessagesCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> this.model.getFeedbackMessages().add("message"));
    }

    @Test
    void theApplicationInfoIsReadFromTheBackendAndFromTheClient() {
        ClientVersionInfoInterface clientVersion = mock(ClientVersionInfoInterface.class);
        when(clientVersion.getVersion()).thenReturn("1.1");
        when(clientVersion.getBuildDate()).thenReturn(Instant.parse("2026-10-27T09:00:00Z"));
        when(this.backend.getApplicationName()).thenReturn("MiniGit");
        when(this.backend.getDevelopers()).thenReturn(List.of("Matteo Maruca", "Andrea Pezzolla"));
        when(this.backend.getBackendVersion()).thenReturn("1.0");
        when(this.backend.getBackendBuildDate()).thenReturn(Instant.parse("2026-10-27T08:00:00Z"));

        MiniGitModel model = new MiniGitModel(this.backend, clientVersion);

        assertEquals("MiniGit", model.getApplicationName());
        assertEquals(List.of("Matteo Maruca", "Andrea Pezzolla"), model.getDevelopers());
        assertEquals("1.1", model.getClientVersion());
        assertEquals(Instant.parse("2026-10-27T09:00:00Z"), model.getClientBuildDate());
        assertEquals("1.0", model.getBackendVersion());
        assertEquals(Instant.parse("2026-10-27T08:00:00Z"), model.getBackendBuildDate());
    }
}
