package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.controller.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.frontend.event.*;
import ch.supsi.minigit.frontend.event.snapshot.FileContentState;
import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;
import ch.supsi.minigit.frontend.event.snapshot.RepositoryInfoState;
import ch.supsi.minigit.frontend.event.snapshot.RepositoryViewState;
import ch.supsi.minigit.frontend.version.ClientVersionInfo;
import ch.supsi.minigit.frontend.version.ClientVersionInfoInterface;
import ch.supsi.minigit.frontend.view.DataView;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

public class MiniGitModel extends AbstractModel implements MiniGitEventHandler {

    private static MiniGitModel myself;

    // the backend is used only through the interface of its facade
    final private MiniGitControllerFacadeInterface backend;

    final private ClientVersionInfoInterface clientVersion;

    private String currentCommand;

    private List<String> currentCommandOutput = List.of();

    private CommandAction commandAction = CommandAction.NONE;

    private boolean quitting;

    // the file selected in the file manager, null if none is selected
    private String selectedFile;

    // the file in edit mode and its pending content, typed in the text editor and not saved yet: null if none is edited
    private String editedFile;

    private String editedContent;

    // messages for the user feedback area, in the order they were produced
    private final List<String> feedbackMessages = new ArrayList<>();

    protected MiniGitModel() {
        // the backend loads the preferences when it is created: the language and the persistence are applied at startup
        this(MiniGitControllerFacade.getInstance());
    }

    // allows tests to use a mocked backend
    protected MiniGitModel(MiniGitControllerFacadeInterface backend) {
        this(backend, ClientVersionInfo.getInstance());
    }

    // allows tests to use a mocked backend and a mocked version of the client
    protected MiniGitModel(MiniGitControllerFacadeInterface backend, ClientVersionInfoInterface clientVersion) {
        super();
        this.backend = backend;
        this.clientVersion = clientVersion;
    }

    public static MiniGitModel getInstance() {
        if (myself == null) {
            myself = new MiniGitModel();
        }

        return myself;
    }

    @Override
    public String getCurrentCommand() {
        return currentCommand;
    }

    @Override
    public List<String> getCurrentCommandOutput() {
        return this.currentCommandOutput;
    }

    @Override
    public boolean hasClearedOutput() {
        return this.commandAction == CommandAction.CLEAR_OUTPUT;
    }

    @Override
    public boolean hasRequestedPreferences() {
        return this.commandAction == CommandAction.OPEN_PREFERENCES;
    }

    @Override
    public boolean hasRequestedHelp() {
        return this.commandAction == CommandAction.OPEN_HELP;
    }

    @Override
    public boolean hasRequestedAbout() {
        return this.commandAction == CommandAction.OPEN_ABOUT;
    }

    @Override
    public boolean hasRequestedQuit() {
        return this.commandAction == CommandAction.QUIT;
    }

    @Override
    public List<String> getHelp() {
        // built by the backend, already translated
        return this.backend.getHelp();
    }

    // REPOSITORY

    @Override
    public Optional<String> getCurrentRepositoryName() {
        return this.backend.getCurrentRepositoryName();
    }

    @Override
    public Optional<String> getCurrentBranchName() {
        return this.backend.getCurrentBranchName();
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.backend.hasUnsavedChanges();
    }

    // FILES

    @Override
    public List<String> getCurrentBranchFiles() {
        // always the ones of the backend: they change also with the commands (touch, rm, checkout) and with the repository
        return this.backend.getCurrentBranchFileNames();
    }

    @Override
    public void selectFile(String fileName) {
        // another file is only shown, until "Edit file"
        if (!Objects.equals(fileName, this.editedFile)) {
            this.exitEditMode();
        }
        this.selectedFile = fileName;

        // the file actions are enabled only when a file is selected;
        // while the user is asked, the file manager keeps the edited file selected
        //FileSelectChangedEvent
        fireEvent(new FileSelectedChangedEvent(this.getFileManagerState()));
    }

    @Override
    public Optional<String> getSelectedFile() {
        // the selected file may have been deleted, or the branch or the repository may have changed
        return Optional.ofNullable(this.selectedFile)
                .filter(this.getCurrentBranchFiles()::contains);
    }

    @Override
    public Optional<String> getSelectedFileContent() {
        // always the one of the backend: the selected file is in the current branch, so the backend has its content
        return this.getSelectedFile().map(this.backend::readContent);
    }

    @Override
    public void createFile(String fileName) {
        // the backend creates the file and gives the feedback for the user, also in case of errors (e.g. a file with the same name)
        this.addFeedbackMessage(this.backend.addFiles(fileName));

        // the new file is selected in the file manager
        if (this.getCurrentBranchFiles().contains(fileName)) {
            // the new file appears selected in the file manager, the feedback (or the error) in the feedback area
            //FileListChangedEvent + FileSelectChangedEvent
            fireEvent(new FileListChangedEvent(this.getFileManagerState()));
            this.selectFile(fileName);
        }
    }

    @Override
    public void editFile() {
        // the edit starts from the last saved content of the file
        this.getSelectedFile().ifPresent(fileName -> {
            this.editedFile = fileName;
            this.editedContent = this.backend.readContent(fileName);
            fireEvent(new FileEditStateChangedEvent(this.getFileManagerState()));
        });
    }

    @Override
    public Optional<String> getEditedFile() {
        // the edited file may have been deleted, or the branch may have changed
        return Optional.ofNullable(this.editedFile)
                .filter(this.getCurrentBranchFiles()::contains);
    }

    @Override
    public Optional<String> getEditedContent() {
        return this.getEditedFile().map(fileName -> this.editedContent);
    }

    @Override
    public void changeEditedContent(String content) {
        boolean wasUnsaved = this.hasUnsavedEdits();

        this.getEditedFile().ifPresent(fileName -> {
            this.editedContent = content;
            // the backend knows the pending edits too: ls -l shows the file as unsaved (*), like the file manager
            this.backend.changeFileContent(fileName, content);
        });

        if (wasUnsaved != this.hasUnsavedEdits()) {
            fireEvent(new FileEditStateChangedEvent(this.getFileManagerState()));
        }
    }

    @Override
    public boolean hasUnsavedEdits() {
        // typing back the last saved content leaves no unsaved edits
        return this.getEditedFile()
                .map(editedFile -> !Objects.equals(this.editedContent, this.backend.readContent(editedFile)))
                .orElse(false);
    }

    @Override
    public void saveFile() {
        // the backend saves the content and gives the feedback for the user, also in case of errors
        this.getEditedFile().ifPresent(fileName -> {
            this.addFeedbackMessage(this.backend.saveFile(fileName, this.editedContent));

            this.exitEditMode();
            fireEvent(new FileEditStateChangedEvent(this.getFileManagerState()));
        });
    }

    @Override
    public void resetFile() {
        // the backend gives the file its last saved content, shown again by the text editor, and the feedback for the user
        this.getEditedFile().ifPresent(fileName -> {
            this.addFeedbackMessage(this.backend.resetFile(fileName));

            this.exitEditMode();
            fireEvent(new FileEditStateChangedEvent(this.getFileManagerState()));
        });
    }

    @Override
    public void deleteFile() {
        // the backend removes the file and gives the feedback for the user, also in case of errors
        this.getSelectedFile().ifPresent(fileName -> {
            this.addFeedbackMessage(this.backend.removeFiles(fileName));
            // the text editor does not show the deleted file anymore

            this.selectFile(null);

            FileManagerState state = this.getFileManagerState();

            fireEvent(new FileListChangedEvent(state));
            fireEvent(new FileSelectedChangedEvent(state));
            fireEvent(new FileEditStateChangedEvent(state));
        });
    }

    private void exitEditMode() {
        // pending edits that were neither saved nor reset are lost: the backend goes back to the last saved content too
        if (this.editedFile != null && this.hasUnsavedEdits()) {
            this.backend.resetFileContent(this.editedFile);
        }

        this.editedFile = null;
        this.editedContent = null;
    }

    // APPLICATION

    @Override
    public void quit() {
        this.quitting = true;
    }

    @Override
    public boolean isQuitting() {
        return this.quitting;
    }

    // TRANSLATIONS

    @Override
    public String translate(String key, Object... arguments) {
        return this.backend.translate(key, arguments);
    }

    @Override
    public ResourceBundle getResourceBundle() {
        return this.backend.getResourceBundle();
    }

    // FEEDBACK

    @Override
    public List<String> getFeedbackMessages() {
        return List.copyOf(this.feedbackMessages);
    }

    // PREFERENCES

    @Override
    public String getLanguage() {
        return this.backend.getLanguage();
    }

    @Override
    public String getPersistence() {
        return this.backend.getPersistence();
    }

    @Override
    public List<String> getSupportedLanguages() {
        return this.backend.getSupportedLanguages();
    }

    @Override
    public List<String> getSupportedPersistences() {
        return this.backend.getSupportedPersistences();
    }

    @Override
    public void savePreferences(String language, String persistence) {
        // the backend saves only the changed preferences and gives the feedback for the user, also in case of errors
        this.addFeedbackMessage(this.backend.savePreferences(language, persistence));
    }

    @Override
    public boolean isOpenRepo() {
        return backend.isOpenRepo();
    }

    // COMMANDS
    @Override
    public void executeCommand(String command) {
        RepositoryViewState before = this.getRepositoryViewState();

        //Execute the command
        List<String> result = this.backend.executeCommand(command);
        RepositoryViewState after = this.getRepositoryViewState();

        //Change something in the views
        this.fireChanges(before, after);

        //print the result in the feedback/Cli
        this.showResult(command, result);
    }

    //TODO delete we use only one
    @Override
    public void executeCliCommand(String command) {
        RepositoryViewState before = this.getRepositoryViewState();

        //Execute the command
        List<String> result = this.backend.executeCommand(command);
        RepositoryViewState after = this.getRepositoryViewState();

        //Change something in the views
        this.fireChanges(before, after);

        //print the result in the feedback/Cli
        this.showResult(command, result);
    }

    // the backend parses and executes the command, its output (already translated) goes to the feedback area
    private void showResult(String command, List<String> result) {
        this.currentCommand = command;
        this.currentCommandOutput = List.copyOf(result);

        if(!result.isEmpty() && result.getFirst().equals("clear")) {
            this.commandAction = CommandAction.CLEAR_OUTPUT;
            this.feedbackMessages.clear();
            this.addFeedbackMessage("");
        } else {
            result.forEach(this::addFeedbackMessage);
        }

        this.forgetRemovedFiles();
    }

    // a command can remove the selected or the edited file (rm): a new file with the same name (touch) is neither
    // selected nor in edit mode with the pending content of the removed one
    private void forgetRemovedFiles() {
        if (this.getEditedFile().isEmpty()) {
            this.exitEditMode();
        }
        if (this.getSelectedFile().isEmpty()) {
            this.selectedFile = null;
        }
    }

    //Repository

    @Override
    public void newRepository() {
        // a file with the same name in another repository is not the edited one
        this.exitEditMode();

        // the backend creates the repository and gives the feedback for the user, also in case of errors
        this.addFeedbackMessage(this.backend.newRepository());

        FileManagerState state = this.getFileManagerState();

        fireEvent(new FileListChangedEvent(state));
        fireEvent(new FileSelectedChangedEvent(state));
        fireEvent(new FileEditStateChangedEvent(state));
    }

    @Override
    public void saveRepository() {
        // the backend saves the repository and gives the feedback for the user, also in case of errors
        this.addFeedbackMessage(this.backend.saveRepository());
    }

    @Override
    public void saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        this.addFeedbackMessage(this.backend.saveRepositoryAs(repositoryInfo, overwrite));
    }

    @Override
    public boolean isRepositorySaved() {
        return this.backend.isRepositorySaved();
    }

    @Override
    public boolean repositoryExists(String repositoryInfo) {
        return this.backend.repositoryExists(repositoryInfo);
    }

    @Override
    public List<String> listSavedRepositories() {
        return this.backend.listSavedRepositories();
    }

    //Open repo method
    @Override
    public void openRepository(String repositoryInfo) {
        this.exitEditMode();
        this.addFeedbackMessage(this.backend.loadRepository(repositoryInfo));

        FileManagerState state = this.getFileManagerState();

        fireEvent(new FileListChangedEvent(state));
        fireEvent(new FileSelectedChangedEvent(state));
        fireEvent(new FileEditStateChangedEvent(state));
    }

    // ABOUT

    @Override
    public String getApplicationName() {
        return this.backend.getApplicationName();
    }

    @Override
    public List<String> getDevelopers() {
        return this.backend.getDevelopers();
    }

    @Override
    public String getClientVersion() {
        return this.clientVersion.getVersion();
    }

    @Override
    public Instant getClientBuildDate() {
        return this.clientVersion.getBuildDate();
    }

    @Override
    public String getBackendVersion() {
        return this.backend.getBackendVersion();
    }

    @Override
    public Instant getBackendBuildDate() {
        return this.backend.getBackendBuildDate();
    }

    //Branch //TODO non esiste un bottone per cambiare branch ma solo da commandLine (New Branch ne crea uno nuovo) (mi sa da rimuovere)
    @Override
    public void checkoutBranch(String branchName) {
        this.addFeedbackMessage(backend.checkoutBranch(branchName));
    }

    @Override
    public void checkoutNewBranch(String branchName) {
       backend.checkoutNewBranch(branchName).forEach(this::addFeedbackMessage);
    }

    // ========== Support methods ==========

    private void addFeedbackMessage(String feedbackMessage){
        this.feedbackMessages.add(feedbackMessage);
        fireEvent(new FeedbackAddEvent(feedbackMessages));
    }

    //Costruisce lo snapshot totale per i command
    private RepositoryViewState getRepositoryViewState() {
        RepositoryInfoState repository = this.getRepositoryInfoState();

        FileManagerState fileManager = this.getFileManagerState();

        FileContentState content = this.getFileContentState();

        return new RepositoryViewState(repository, fileManager, content);
    }

    //Singoli snapshot per singoli comandi
    private RepositoryInfoState getRepositoryInfoState() {
        return this.isOpenRepo()
                ? new RepositoryInfoState(true, this.getCurrentRepositoryName(), this.getCurrentBranchName())
                : RepositoryInfoState.none();
    }

    private FileManagerState getFileManagerState() {
        return new FileManagerState(
                this.getCurrentBranchFiles(), this.getSelectedFile(), this.getEditedFile(), this.hasUnsavedEdits());
    }

    private FileContentState getFileContentState() {
        Optional<String> shownFile = this.getEditedFile().or(this::getSelectedFile);

        return shownFile.isEmpty()
                ? FileContentState.none()
                : new FileContentState(shownFile, this.getEditedContent().or(this::getSelectedFileContent).orElse(" "), this.getEditedFile().isPresent());
    }

    private void fireChanges(RepositoryViewState before, RepositoryViewState after){
        //Before
        FileContentState beforeContent = before.fileContentState();
        FileManagerState beforeManager = before.fileManagerState();
        RepositoryInfoState beforeRepo = before.repositoryInfoState();

        //After
        FileContentState afterContent = after.fileContentState();
        FileManagerState afterManager = after.fileManagerState();
        RepositoryInfoState afterRepo = after.repositoryInfoState();

        if (!beforeRepo.equals(afterRepo))
            fireEvent(new RepositoryChangeEvent(afterRepo));
        if (!beforeManager.files().equals(afterManager.files()))
            fireEvent(new FileListChangedEvent(afterManager));
        if (!beforeManager.selectedFile().equals(afterManager.selectedFile()))
            fireEvent(new FileSelectedChangedEvent(afterManager));
        if (!beforeManager.editedFile().equals(afterManager.editedFile()) || beforeManager.hasUnsavedEdits() != afterManager.hasUnsavedEdits())
            fireEvent(new FileEditStateChangedEvent(afterManager));
        if (!beforeContent.equals(afterContent))
            fireEvent(new FileContentChangeEvent(afterContent));
    }
}
