package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.controller.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.frontend.version.ClientVersionInfo;
import ch.supsi.minigit.frontend.version.ClientVersionInfoInterface;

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

    // the action asked by the current command, null for the other commands
    private CommandAction requestedAction;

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
        return this.requestedAction == CommandAction.CLEAR_OUTPUT;
    }

    @Override
    public Optional<CommandAction> getRequestedAction() {
        return Optional.ofNullable(this.requestedAction);
    }

    @Override
    public List<String> getHelp() {
        // built by the backend, already translated
        return this.backend.getHelp();
    }

    @Override
    public List<String> getCliMenu() {
        return this.backend.getCliMenu();
    }

    @Override
    public List<String> getRepositoryHelp() {
        return this.backend.getRepositoryHelp();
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
        this.feedbackMessages.add(this.backend.addFiles(fileName));

        // the new file is selected in the file manager
        if (this.getCurrentBranchFiles().contains(fileName)) {
            this.selectFile(fileName);
        }
    }

    @Override
    public void editFile() {
        // the edit starts from the last saved content of the file
        this.getSelectedFile().ifPresent(fileName -> {
            this.editedFile = fileName;
            this.editedContent = this.backend.readContent(fileName);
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
        this.getEditedFile().ifPresent(fileName -> {
            this.editedContent = content;
            // the backend knows the pending edits too: ls -l shows the file as unsaved (*), like the file manager
            this.backend.changeFileContent(fileName, content);
        });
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
            this.feedbackMessages.add(this.backend.saveFile(fileName, this.editedContent));
            this.exitEditMode();
        });
    }

    @Override
    public void resetFile() {
        // the backend gives the file its last saved content, shown again by the text editor, and the feedback for the user
        this.getEditedFile().ifPresent(fileName -> {
            this.feedbackMessages.add(this.backend.resetFile(fileName));
            this.exitEditMode();
        });
    }

    @Override
    public void deleteFile() {
        // the backend removes the file and gives the feedback for the user, also in case of errors
        this.getSelectedFile().ifPresent(fileName -> {
            this.feedbackMessages.add(this.backend.removeFiles(fileName));
            // the text editor does not show the deleted file anymore
            this.selectFile(null);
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
        this.feedbackMessages.add(this.backend.savePreferences(language, persistence));
    }

    @Override
    public boolean isOpenRepo() {
        return backend.isOpenRepo();
    }

    // COMMANDS
    @Override
    public void executeCommand(String command) {
        this.showResult(command, this.backend.executeCommand(command));
    }

    @Override
    public void executeCliCommand(String command) {
        // the CLI offers also its menu (e.g. n for a new repository), the GUI command line does not
        this.showResult(command, this.backend.executeCliCommand(command));
    }

    // the backend parses and executes the command, its output (already translated) goes to the feedback area
    private void showResult(String command, List<String> result) {
        this.currentCommand = command;
        // an action is answered with its keyword only; a new command forgets the action of the previous one
        this.requestedAction = result.size() == 1 ? CommandAction.fromKeyword(result.getFirst()).orElse(null) : null;

        // the keyword of an action is not an output for the user: the views do the action
        this.currentCommandOutput = this.requestedAction == null ? List.copyOf(result) : List.of();

        if (this.hasClearedOutput()) {
            this.feedbackMessages.clear();
        }
        this.feedbackMessages.addAll(this.currentCommandOutput);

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

    @Override
    public void newRepository() {
        // a file with the same name in another repository is not the edited one
        this.exitEditMode();

        // the backend creates the repository and gives the feedback for the user, also in case of errors
        this.feedbackMessages.add(this.backend.newRepository());
    }

    @Override
    public void saveRepository() {
        // the backend saves the repository and gives the feedback for the user, also in case of errors
        this.feedbackMessages.add(this.backend.saveRepository());
    }

    @Override
    public void saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        this.feedbackMessages.add(this.backend.saveRepositoryAs(repositoryInfo, overwrite));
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
        this.feedbackMessages.add(this.backend.loadRepository(repositoryInfo));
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
        this.feedbackMessages.add(backend.checkoutBranch(branchName));
    }

    @Override
    public void checkoutNewBranch(String branchName) {
       this.feedbackMessages.addAll(backend.checkoutNewBranch(branchName));
    }
}
