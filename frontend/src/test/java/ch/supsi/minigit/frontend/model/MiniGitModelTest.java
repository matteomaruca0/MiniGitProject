package ch.supsi.minigit.frontend.model;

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

    @BeforeEach
    void setUp() {
        this.backend = mock(MiniGitControllerFacadeInterface.class);
        when(this.backend.getLanguage()).thenReturn("en-US");
        when(this.backend.getPersistence()).thenReturn("filesystem");
        when(this.backend.executeCommand(anyString())).thenReturn(List.of());
        when(this.backend.executeCliCommand(anyString())).thenReturn(List.of());

        this.model = new MiniGitModel(this.backend, mock(ClientVersionInfoInterface.class));
    }

    @Test
    void anExecutedCommandBecomesTheCurrentOne() {
        this.model.executeCommand("branch -l");

        assertEquals("branch -l", this.model.getCurrentCommand());
    }

    @Test
    void thereIsNoCommandOutputAtStart() {
        assertTrue(this.model.getCurrentCommandOutput().isEmpty());
        assertFalse(this.model.hasClearedOutput());
    }

    @Test
    void theCommandOutputIsTheOneOfTheCurrentCommandOnly() {
        when(this.backend.executeCliCommand("push")).thenReturn(List.of("push: command not found"));
        when(this.backend.executeCliCommand("branch -l")).thenReturn(List.of("main", "dev"));

        this.model.executeCliCommand("push");
        this.model.executeCliCommand("branch -l");

        assertEquals(List.of("main", "dev"), this.model.getCurrentCommandOutput());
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
        when(this.backend.executeCommand("push")).thenReturn(List.of("push: command not found"));
        when(this.backend.executeCommand("branch -l")).thenReturn(List.of("main", "dev"));

        this.model.executeCommand("push");
        this.model.executeCommand("branch -l");

        assertEquals(List.of("push: command not found", "main", "dev"), this.model.getFeedbackMessages());
    }

    @Test
    void theKeywordOfAnActionBecomesTheRequestedActionAndNotAnOutput() {
        when(this.backend.executeCliCommand("p")).thenReturn(List.of("get.preferences"));
        when(this.backend.executeCliCommand("h")).thenReturn(List.of("get.help"));
        when(this.backend.executeCliCommand("a")).thenReturn(List.of("get.about"));
        when(this.backend.executeCliCommand("q")).thenReturn(List.of("quit"));

        this.model.executeCliCommand("p");
        assertEquals(Optional.of(CommandAction.OPEN_PREFERENCES), this.model.getRequestedAction());
        this.model.executeCliCommand("h");
        assertEquals(Optional.of(CommandAction.OPEN_HELP), this.model.getRequestedAction());
        this.model.executeCliCommand("a");
        assertEquals(Optional.of(CommandAction.OPEN_ABOUT), this.model.getRequestedAction());
        this.model.executeCliCommand("q");
        assertEquals(Optional.of(CommandAction.QUIT), this.model.getRequestedAction());

        assertTrue(this.model.getCurrentCommandOutput().isEmpty());
        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void theMenuOfTheCliRequestsTheRepositoryActions() {
        when(this.backend.executeCliCommand("n")).thenReturn(List.of("new.repository"));
        when(this.backend.executeCliCommand("o")).thenReturn(List.of("open.repository"));
        when(this.backend.executeCliCommand("s")).thenReturn(List.of("save.repository"));
        when(this.backend.executeCliCommand("sa")).thenReturn(List.of("save.repository.as"));

        this.model.executeCliCommand("n");
        assertEquals(Optional.of(CommandAction.NEW_REPOSITORY), this.model.getRequestedAction());
        this.model.executeCliCommand("o");
        assertEquals(Optional.of(CommandAction.OPEN_REPOSITORY), this.model.getRequestedAction());
        this.model.executeCliCommand("s");
        assertEquals(Optional.of(CommandAction.SAVE_REPOSITORY), this.model.getRequestedAction());
        this.model.executeCliCommand("sa");
        assertEquals(Optional.of(CommandAction.SAVE_REPOSITORY_AS), this.model.getRequestedAction());

        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void onlyTheCliOffersTheCommandsForTheCliOnly() {
        // the backend knows the client of the command line: the GUI command line does not offer the menu of the CLI
        this.model.executeCommand("n");
        this.model.executeCliCommand("n");

        verify(this.backend).executeCommand("n");
        verify(this.backend).executeCliCommand("n");
    }

    @Test
    void theMenuAndTheRepositoryCommandsOfTheCliAreReadFromTheBackend() {
        when(this.backend.getCliMenu()).thenReturn(List.of("n  -> Create a new repository"));
        when(this.backend.getRepositoryHelp()).thenReturn(List.of("touch FILE... -> Add file(s) to the repository"));

        assertEquals(List.of("n  -> Create a new repository"), this.model.getCliMenu());
        assertEquals(List.of("touch FILE... -> Add file(s) to the repository"), this.model.getRepositoryHelp());
    }

    @Test
    void theOtherCommandsRequestNoAction() {
        when(this.backend.executeCliCommand("p")).thenReturn(List.of("get.preferences"));
        when(this.backend.executeCliCommand("branch -l")).thenReturn(List.of("main"));

        this.model.executeCliCommand("p");
        this.model.executeCliCommand("branch -l");

        assertTrue(this.model.getRequestedAction().isEmpty());
        assertEquals(List.of("main"), this.model.getCurrentCommandOutput());
    }

    @Test
    void clearClearsTheOutputOfThePreviousCommandsOnly() {
        when(this.backend.executeCliCommand("push")).thenReturn(List.of("push: command not found"));
        when(this.backend.executeCliCommand("clear")).thenReturn(List.of("clear"));
        when(this.backend.executeCliCommand("branch -l")).thenReturn(List.of("main"));

        this.model.executeCliCommand("push");
        this.model.executeCliCommand("clear");

        assertTrue(this.model.hasClearedOutput());
        assertTrue(this.model.getCurrentCommandOutput().isEmpty());
        assertTrue(this.model.getFeedbackMessages().isEmpty());

        // the next command does not clear the output again
        this.model.executeCliCommand("branch -l");

        assertFalse(this.model.hasClearedOutput());
        assertEquals(List.of("main"), this.model.getFeedbackMessages());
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
        when(this.backend.saveRepository()).thenReturn("not open");

        this.model.saveRepository();

        verify(this.backend).saveRepository();
        assertEquals(List.of("not open"), this.model.getFeedbackMessages());
    }

    @Test
    void theRepositoryIsSavedAsByTheBackendWithTheConfirmationToOverwrite() {
        when(this.backend.saveRepositoryAs("minigit", true)).thenReturn("saved");

        this.model.saveRepositoryAs("minigit", true);

        verify(this.backend).saveRepositoryAs("minigit", true);
        assertEquals(List.of("saved"), this.model.getFeedbackMessages());
    }

    @Test
    void theSavedRepositoriesAndWhetherTheyExistAreTheOnesOfTheBackend() {
        when(this.backend.listSavedRepositories()).thenReturn(List.of("a", "b"));
        when(this.backend.repositoryExists("a")).thenReturn(true);
        when(this.backend.isRepositorySaved()).thenReturn(true);

        assertEquals(List.of("a", "b"), this.model.listSavedRepositories());
        assertTrue(this.model.repositoryExists("a"));
        assertFalse(this.model.repositoryExists("c"));
        assertTrue(this.model.isRepositorySaved());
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
