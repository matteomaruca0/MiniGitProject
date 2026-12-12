package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.dto.*;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.frontend.event.FeedbackAddEvent;
import ch.supsi.minigit.frontend.event.FileSelectedChangeEvent;
import ch.supsi.minigit.frontend.event.QuitEvent;
import ch.supsi.minigit.frontend.version.ClientVersionInfoInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
        when(this.backend.getPreferences()).thenReturn(new PreferencesDTO(
                "en-US", "filesystem", List.of("en-US", "it-CH"), List.of("filesystem", "database")));
        when(this.backend.executeCommand(anyString())).thenReturn(info());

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
    }

    @Test
    void theCommandOutputIsTheOneOfTheCurrentCommandOnly() {
        when(this.backend.executeCommand("push")).thenReturn(info("push: command not found"));
        when(this.backend.executeCommand("branch -l")).thenReturn(info("main", "dev"));

        this.model.executeCommand("push");
        this.model.executeCommand("branch -l");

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
        when(this.backend.executeCommand("push")).thenReturn(info("push: command not found"));
        when(this.backend.executeCommand("branch -l")).thenReturn(info("main", "dev"));

        this.model.executeCommand("push");
        this.model.executeCommand("branch -l");

        assertEquals(List.of("push: command not found", "main", "dev"), this.model.getFeedbackMessages());
    }

    @Test
    void clearClearsTheFeedbackOfThePreviousCommandsOnly() {
        when(this.backend.executeCommand("push")).thenReturn(info("push: command not found"));
        when(this.backend.executeCommand("clear")).thenReturn(clear());
        when(this.backend.executeCommand("branch -l")).thenReturn(info("main"));
        // the feedback received by the views at every event
        List<List<String>> feedbacks = new ArrayList<>();
        this.model.addObserver(event -> feedbacks.add(List.copyOf(event.getFeedbackMessages())), FeedbackAddEvent.class);

        this.model.executeCommand("push");
        this.model.executeCommand("clear");

        // the views receive an empty feedback: they clear their output area
        assertTrue(this.model.getFeedbackMessages().isEmpty());
        assertEquals(List.of(), feedbacks.getLast());

        // the next command does not clear the feedback again
        this.model.executeCommand("branch -l");

        assertEquals(List.of("main"), this.model.getFeedbackMessages());
    }

    // an empty feedback means clear for the views: a command without output must not send one
    @Test
    void aCommandWithoutOutputDoesNotNotifyTheViews() {
        List<List<String>> feedbacks = new ArrayList<>();
        this.model.addObserver(event -> feedbacks.add(List.copyOf(event.getFeedbackMessages())), FeedbackAddEvent.class);

        this.model.executeCommand("ls");

        assertTrue(feedbacks.isEmpty());
    }

    @Test
    void theQuitIsNotifiedToTheViews() {
        List<QuitEvent> events = new ArrayList<>();
        this.model.addObserver(events::add, QuitEvent.class);

        this.model.quit();

        assertEquals(1, events.size());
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
        assertEquals("en-US", this.model.getLanguage());
        assertEquals("filesystem", this.model.getPersistence());
        assertEquals(List.of("en-US", "it-CH"), this.model.getSupportedLanguages());
        assertEquals(List.of("filesystem", "database"), this.model.getSupportedPersistences());
    }

    @Test
    void thePreferencesAreSavedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.savePreferences("it-CH", "database")).thenReturn(info("saved"));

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
        when(this.backend.readContent("b.txt")).thenReturn(Optional.of("hello"));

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
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));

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
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of(""));
        this.model.selectFile("a.txt");

        // the content of a file that is not in edit mode does not change
        this.model.changeEditedContent("ignored");
        assertEquals(Optional.empty(), this.model.getEditedContent());

        this.model.editFile();
        this.model.changeEditedContent("hello");

        assertEquals(Optional.of("hello"), this.model.getEditedContent());
        verify(this.backend, never()).saveFile(any(FileContentDTO.class));
    }

    @Test
    void thePendingContentIsSentToTheBackendWhichKnowsTheFileIsUnsaved() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of(""));
        this.model.selectFile("a.txt");

        this.model.changeEditedContent("ignored");
        verify(this.backend, never()).changeFileContent(any(FileContentDTO.class));

        this.model.editFile();
        this.model.changeEditedContent("hello");

        verify(this.backend).changeFileContent(new FileContentDTO("a.txt", "hello"));
    }

    @Test
    void leavingTheEditModeWithoutSavingNorResettingDiscardsThePendingContentInTheBackendToo() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
        when(this.backend.resetFile("a.txt")).thenReturn(info("File 'a.txt' reset"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        this.model.selectFile("b.txt");

        // the pending edits are not discarded silently: the user gets the feedback of the reset
        verify(this.backend).resetFile("a.txt");
        assertEquals(List.of("File 'a.txt' reset"), this.model.getFeedbackMessages());
    }

    @Test
    void leavingTheEditModeWithoutPendingEditsDoesNotResetTheFile() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
        this.model.selectFile("a.txt");
        this.model.editFile();

        this.model.selectFile("b.txt");

        verify(this.backend, never()).resetFile(anyString());
        assertTrue(this.model.getFeedbackMessages().isEmpty());
    }

    @Test
    void savingSavesThePendingContentThroughTheBackendThenExitsTheEditMode() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of(""));
        when(this.backend.saveFile(new FileContentDTO("a.txt", "hello"))).thenReturn(info("File 'a.txt' saved"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("hello");

        this.model.saveFile();

        verify(this.backend).saveFile(new FileContentDTO("a.txt", "hello"));
        assertEquals(List.of("File 'a.txt' saved"), this.model.getFeedbackMessages());
        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
    }

    @Test
    void theEditedFileChangedFromItsSavedContentHasUnsavedEdits() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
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
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of(""));
        when(this.backend.saveFile(new FileContentDTO("a.txt", "hello"))).thenReturn(info("File 'a.txt' saved"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("hello");

        this.model.saveFile();

        assertFalse(this.model.hasUnsavedEdits());
    }

    @Test
    void resettingDiscardsThePendingContentThroughTheBackendThenExitsTheEditMode() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
        when(this.backend.resetFile("a.txt")).thenReturn(info("File 'a.txt' reset"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("hello");

        this.model.resetFile();

        verify(this.backend).resetFile("a.txt");
        verify(this.backend, never()).saveFile(any(FileContentDTO.class));
        assertEquals(List.of("File 'a.txt' reset"), this.model.getFeedbackMessages());
        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertFalse(this.model.hasUnsavedEdits());
        assertEquals(Optional.of("saved"), this.model.getSelectedFileContent());
    }

    @Test
    void theSelectedFileIsDeletedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.removeFiles("b.txt")).thenReturn(info("File 'b.txt' deleted"));
        this.model.selectFile("b.txt");

        this.model.deleteFile();

        verify(this.backend).removeFiles("b.txt");
        assertEquals(List.of("File 'b.txt' deleted"), this.model.getFeedbackMessages());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
    }

    @Test
    void deletingTheEditedFileExitsTheEditMode() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of(""));
        when(this.backend.removeFiles("a.txt")).thenReturn(info("File 'a.txt' deleted"));
        when(this.backend.resetFile("a.txt")).thenReturn(info("File 'a.txt' reset"));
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
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of());
        this.model.executeCommand("rm a.txt");
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of(""));
        this.model.executeCommand("touch a.txt");

        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals(Optional.empty(), this.model.getSelectedFile());
        assertFalse(this.model.hasUnsavedEdits());
    }

    @Test
    void aCommandKeepsTheEditedFileIfItIsStillInTheCurrentBranch() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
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
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        assertEquals(Optional.of("a.txt"), this.model.getEditedFile());

        this.model.selectFile("b.txt");

        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertEquals(Optional.empty(), this.model.getEditedContent());
    }

    @Test
    void aNewFileIsCreatedByTheBackendAndSelected() {
        when(this.backend.addFiles("a.txt")).thenReturn(info("File 'a.txt' created"));
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        this.model.selectFile("b.txt");

        this.model.createFile("a.txt");

        verify(this.backend).addFiles("a.txt");
        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertEquals(List.of("File 'a.txt' created"), this.model.getFeedbackMessages());
    }

    @Test
    void aFileThatIsNotCreatedIsNotSelected() {
        when(this.backend.addFiles("   ")).thenReturn(error("Invalid name '   '"));
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        this.model.selectFile("b.txt");

        this.model.createFile("   ");

        assertEquals(Optional.of("b.txt"), this.model.getSelectedFile());
        assertEquals(List.of("Invalid name '   '"), this.model.getFeedbackMessages());
    }

    @Test
    void theRepositoryIsCreatedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.newRepository()).thenReturn(error("already open"));

        this.model.newRepository();

        verify(this.backend).newRepository();
        assertEquals(List.of("already open"), this.model.getFeedbackMessages());
    }

    @Test
    void theRepositoryIsSavedByTheBackendWhichGivesTheFeedback() {
        when(this.backend.saveRepository()).thenReturn(error("not open"));

        this.model.saveRepository();

        verify(this.backend).saveRepository();
        assertEquals(List.of("not open"), this.model.getFeedbackMessages());
    }

    @Test
    void theRepositoryIsSavedAsByTheBackendWithTheConfirmationToOverwrite() {
        when(this.backend.saveRepositoryAs("minigit", true)).thenReturn(info("saved"));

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
        when(this.backend.savePreferences("en-US", "filesystem")).thenReturn(info("unchanged"));
        when(this.backend.savePreferences("it-CH", "filesystem")).thenReturn(info("saved"));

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
        when(this.backend.getAboutInfo()).thenReturn(new AboutInfoDTO("MiniGit", "1.0",
                Instant.parse("2026-10-27T08:00:00Z"), List.of("Matteo Maruca", "Andrea Pezzolla")));

        MiniGitModel model = new MiniGitModel(this.backend, clientVersion);

        assertEquals("MiniGit", model.getApplicationName());
        assertEquals(List.of("Matteo Maruca", "Andrea Pezzolla"), model.getDevelopers());
        assertEquals("1.1", model.getClientVersion());
        assertEquals(Instant.parse("2026-10-27T09:00:00Z"), model.getClientBuildDate());
        assertEquals("1.0", model.getBackendVersion());
        assertEquals(Instant.parse("2026-10-27T08:00:00Z"), model.getBackendBuildDate());
    }

    // a file without a content in the backend is not edited: saving would empty it
    @Test
    void aFileWithoutContentIsNotEdited() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.empty());
        this.model.selectFile("a.txt");

        this.model.editFile();

        assertEquals(Optional.empty(), this.model.getEditedFile());
    }

    @Test
    void withoutASelectedFileTheBackendIsNotAskedForAContent() {
        this.model.getSelectedFileContent();

        verify(this.backend, never()).readContent(any());
    }

    // the views are told of every selection, also of the one of no file without a file in edit mode
    @Test
    void everySelectionIsNotifiedToTheViews() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        List<FileSelectedChangeEvent> events = new ArrayList<>();
        this.model.addObserver(events::add, FileSelectedChangeEvent.class);

        this.model.selectFile("a.txt");
        this.model.selectFile(null);

        assertEquals(2, events.size());
    }

    // if the pending edits cannot be discarded, the edited file stays selected and in edit mode, with the error
    @Test
    void theEditedFileStaysSelectedIfItsPendingEditsCannotBeDiscarded() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt", "b.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
        when(this.backend.resetFile("a.txt")).thenReturn(error("not found"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        this.model.selectFile("b.txt");

        assertEquals(Optional.of("a.txt"), this.model.getSelectedFile());
        assertEquals(Optional.of("a.txt"), this.model.getEditedFile());
        assertEquals(List.of("not found"), this.model.getFeedbackMessages());
    }

    @Test
    void theRepositoryIsNotChangedIfThePendingEditsCannotBeDiscarded() {
        when(this.backend.getCurrentBranchFileNames()).thenReturn(List.of("a.txt"));
        when(this.backend.readContent("a.txt")).thenReturn(Optional.of("saved"));
        when(this.backend.resetFile("a.txt")).thenReturn(error("not found"));
        this.model.selectFile("a.txt");
        this.model.editFile();
        this.model.changeEditedContent("pending");

        this.model.newRepository();
        this.model.openRepository("minigit");

        verify(this.backend, never()).newRepository();
        verify(this.backend, never()).loadRepository(anyString());
    }

    // the FXML %key texts are the translations of the backend, read once
    @Test
    void theResourceBundleHasTheTranslationsOfTheBackend() {
        when(this.backend.getTranslations()).thenReturn(new TranslationsDTO("it-CH", Map.of("action.quit", "Esci")));

        assertEquals("Esci", this.model.getResourceBundle().getString("action.quit"));
        assertSame(this.model.getResourceBundle(), this.model.getResourceBundle());
        verify(this.backend, times(1)).getTranslations();
    }

    // the feedback of the backend: INFO for a successful action or the output of a command, ERROR for an error,
    // CLEAR for the clear command
    private static FeedbackDTO info(String... messages) {
        return new FeedbackDTO(List.of(messages), FeedbackType.INFO);
    }

    private static FeedbackDTO error(String message) {
        return new FeedbackDTO(List.of(message), FeedbackType.ERROR);
    }

    private static FeedbackDTO clear() {
        return new FeedbackDTO(List.of(), FeedbackType.CLEAR);
    }
}
