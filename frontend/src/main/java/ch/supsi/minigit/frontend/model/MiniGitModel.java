package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.dto.FileContentDTO;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.frontend.event.*;
import ch.supsi.minigit.frontend.version.ClientVersionInfoInterface;
import com.google.inject.Inject;

import java.time.Instant;
import java.util.*;

public class MiniGitModel extends AbstractModel implements MiniGitEventHandler {

    // the backend is used only through the interface of its facade
    final private MiniGitControllerFacadeInterface backend;

    final private ClientVersionInfoInterface clientVersion;

    private ResourceBundle resourceBundle;

    private String currentCommand;

    private List<String> currentCommandOutput = List.of();

    private boolean quitting;

    // the file selected in the file manager, null if none is selected
    private String selectedFile;

    // the file in edit mode and its pending content, typed in the text editor and not saved yet: null if none is edited
    private String editedFile;

    private String editedContent;

    // messages for the user feedback area, in the order they were produced
    private final List<String> feedbackMessages = new ArrayList<>();

    // the backend loads the preferences when it is created: the language and the persistence are applied at startup;
    // the tests use a mocked backend and a mocked version of the client
    @Inject
    protected MiniGitModel(MiniGitControllerFacadeInterface backend, ClientVersionInfoInterface clientVersion) {
        super();
        this.backend = backend;
        this.clientVersion = clientVersion;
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
        // another file is only shown, until "Edit file": if the pending edits cannot be discarded,
        // the edited file stays selected and in edit mode, and only the error is shown
        if (!Objects.equals(fileName, this.editedFile) && this.exitEditMode() == FeedbackType.ERROR) {
            return;
        }
        this.selectedFile = fileName;

        // the file actions are enabled only when a file is selected;
        // while the user is asked, the file manager keeps the edited file selected
        //FileSelectChangedEvent
        fireEvent(new FileSelectedChangeEvent());
        fireEvent(new FileContentChangeEvent());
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
        return this.getSelectedFile().flatMap(this.backend::readContent);
    }

    @Override
    public void createFile(String fileName) {
        FeedbackDTO feedbackDTO = this.backend.addFiles(fileName);


        if (feedbackDTO.feedbackType() == FeedbackType.INFO) {
            // the new file is selected in the file manager
            if (this.getCurrentBranchFiles().contains(fileName)) {
                // the new file appears selected in the file manager, the feedback (or the error) in the feedback area
                //FileListChangedEvent + FileSelectChangedEvent
                fireEvent(new FileListChangeEvent());
                this.selectFile(fileName);
            }
        }

        // the backend creates the file and gives the feedback for the user, also in case of errors (e.g. a file with the same name)
        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public void editFile() {
        // the edit starts from the last saved content of the file
        // without a content (e.g. the file is not in the backend anymore) the file is not edited
        this.getSelectedFile().ifPresent(fileName ->
                this.backend.readContent(fileName).ifPresent(content -> {
                    this.editedFile = fileName;
                    this.editedContent = content;
                    fireEvent(new FileEditStateChangeEvent());
                    fireEvent(new FileContentChangeEvent());
                }));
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
            this.backend.changeFileContent(new FileContentDTO(fileName, content));
        });

        if (wasUnsaved != this.hasUnsavedEdits()) {
            fireEvent(new FileEditStateChangeEvent());
        }
    }

    @Override
    public boolean hasUnsavedEdits() {
        // typing back the last saved content leaves no unsaved edits
        return this.getEditedFile()
                .flatMap(this.backend::readContent)
                .map(savedContent -> !Objects.equals(this.editedContent, savedContent))
                .orElse(false);
    }

    @Override
    public void saveFile() {
        // the backend saves the content and gives the feedback for the user, also in case of errors
        this.getEditedFile().ifPresent(fileName -> {
            FeedbackDTO feedbackDTO = this.backend.saveFile(new FileContentDTO(fileName, this.editedContent));

            if (feedbackDTO.feedbackType() == FeedbackType.INFO) {
                this.forgetEditedFile();
                fireEvent(new FileEditStateChangeEvent());
                fireEvent(new FileContentChangeEvent());
            }

            this.addFeedbackMessage(feedbackDTO.messages());
        });
    }

    @Override
    public void resetFile() {
        // the backend gives the file its last saved content, shown again by the text editor, and the feedback for the user
        this.getEditedFile().ifPresent(fileName -> {
            FeedbackDTO feedbackDTO = this.backend.resetFile(fileName);

            if (feedbackDTO.feedbackType() == FeedbackType.INFO) {
                this.forgetEditedFile();
                fireEvent(new FileEditStateChangeEvent());
                fireEvent(new FileContentChangeEvent());
            }

            this.addFeedbackMessage(feedbackDTO.messages());
        });
    }

    @Override
    public void deleteFile() {
        // the backend removes the file and gives the feedback for the user, also in case of errors
        this.getSelectedFile().ifPresent(fileName -> {
            FeedbackDTO feedbackDTO = this.backend.removeFiles(fileName);

            // the text editor does not show the deleted file anymore

            if (feedbackDTO.feedbackType() == FeedbackType.INFO) {
                this.selectFile(null);
                fireEvent(new FileListChangeEvent());
                fireEvent(new FileSelectedChangeEvent());
                fireEvent(new FileEditStateChangeEvent());
            }

            this.addFeedbackMessage(feedbackDTO.messages());
        });
    }

    private FeedbackType exitEditMode() {
        if (this.editedFile != null && this.hasUnsavedEdits()) {
            FeedbackDTO feedbackDTO = this.backend.resetFile(this.editedFile);
            this.addFeedbackMessage(feedbackDTO.messages());
            if (feedbackDTO.feedbackType() == FeedbackType.ERROR) {
                return FeedbackType.ERROR;
            }
        }
        this.forgetEditedFile();
        return FeedbackType.INFO;
    }

    private void forgetEditedFile() {
        this.editedFile = null;
        this.editedContent = null;
    }

    // APPLICATION

    @Override
    public void quit() {
        this.quitting = true;
        this.fireEvent(new QuitEvent());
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
        if (this.resourceBundle == null) {
            Map<String, String> messages = this.backend.getTranslations().messages();

            this.resourceBundle = new ResourceBundle() {
                @Override
                protected Object handleGetObject(String key) {
                    return messages.get(key);
                }

                @Override
                public Enumeration<String> getKeys() {
                    return Collections.enumeration(messages.keySet());
                }
            };
        }
        return this.resourceBundle;
    }

    // FEEDBACK

    @Override
    public List<String> getFeedbackMessages() {
        return List.copyOf(this.feedbackMessages);
    }

    // PREFERENCES

    @Override
    public String getLanguage() {
        // the backend gives all the preferences in one DTO: the views keep asking the model for each value
        return this.backend.getPreferences().language();
    }

    @Override
    public String getPersistence() {
        return this.backend.getPreferences().persistence();
    }

    @Override
    public List<String> getSupportedLanguages() {
        return this.backend.getPreferences().supportedLanguages();
    }

    @Override
    public List<String> getSupportedPersistences() {
        return this.backend.getPreferences().supportedPersistences();
    }

    @Override
    public void savePreferences(String language, String persistence) {
        // the backend saves only the changed preferences and gives the feedback for the user, also in case of errors
        FeedbackDTO feedbackDTO = this.backend.savePreferences(language, persistence);

        //No event cold restart preferences

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public boolean isOpenRepo() {
        return backend.isOpenRepo();
    }

    // COMMANDS
    // (we dont check if is INFO because its managed by the backend if it's an error (the only one error is for the synopsis))
    @Override
    public void executeCommand(String command) {
        FeedbackDTO feedbackDTO = this.backend.executeCommand(command);

        Optional<String> branchBefore = this.getCurrentBranchName();
        this.showResult(command, feedbackDTO.messages(), feedbackDTO.feedbackType() == FeedbackType.CLEAR);
        if (!branchBefore.equals(this.getCurrentBranchName())) {
            this.editedFile = null;
            this.editedContent = null;
        }
        this.fireAll();
    }

    // the backend parses and executes the command, its output (already translated) goes to the feedback area
    private void showResult(String command, List<String> result, boolean clear) {
        this.currentCommand = command;
        this.currentCommandOutput = List.copyOf(result);

        if(clear) {
            this.feedbackMessages.clear();
            fireEvent(new FeedbackAddEvent(feedbackMessages));
        } else {
            this.addFeedbackMessage(result);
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
        // a file with the same name in another repository is not the edited one:
        // if its pending edits cannot be discarded, the repository is not changed
        if (this.exitEditMode() == FeedbackType.ERROR) {
            return;
        }

        FeedbackDTO feedbackDTO = this.backend.newRepository();
        if (feedbackDTO.feedbackType() == FeedbackType.INFO)
            this.fireAll();

        // the backend creates the repository and gives the feedback for the user, also in case of errors
        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public void saveRepository() {
        FeedbackDTO feedbackDTO = this.backend.saveRepository();
        // the backend saves the repository and gives the feedback for the user, also in case of errors
        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public void saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        FeedbackDTO feedbackDTO = this.backend.saveRepositoryAs(repositoryInfo, overwrite);

        if (feedbackDTO.feedbackType() == FeedbackType.INFO)
            this.fireEvent(new RepositoryChangeEvent());

        this.addFeedbackMessage(feedbackDTO.messages());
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
        // if the pending edits of the edited file cannot be discarded, the repository is not changed
        if (this.exitEditMode() == FeedbackType.ERROR) {
            return;
        }

        FeedbackDTO feedbackDTO = this.backend.loadRepository(repositoryInfo);

        if (feedbackDTO.feedbackType() == FeedbackType.INFO)
            this.fireAll();

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    // ABOUT

    @Override
    public String getApplicationName() {
        // the backend gives the information of the about in one DTO: the views keep asking the model for each value
        return this.backend.getAboutInfo().applicationName();
    }

    @Override
    public List<String> getDevelopers() {
        return this.backend.getAboutInfo().developers();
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
        return this.backend.getAboutInfo().backendVersion();
    }

    @Override
    public Instant getBackendBuildDate() {
        return this.backend.getAboutInfo().backendBuildDate();
    }

    //Branch //TODO non esiste un bottone per cambiare branch ma solo da commandLine (New Branch ne crea uno nuovo) (mi sa da rimuovere)
    @Override
    public void checkoutBranch(String branchName) {
        FeedbackDTO feedbackDTO = backend.checkoutBranch(branchName);

        if (feedbackDTO.feedbackType() == FeedbackType.INFO)
            fireAll();

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public void checkoutNewBranch(String branchName) {
        FeedbackDTO feedbackDTO = backend.checkoutNewBranch(branchName);

        if (feedbackDTO.feedbackType() == FeedbackType.INFO)
            fireAll();

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    // ========== Support methods ==========
    private void addFeedbackMessage(List<String> messages){
        // nothing to show: no event, an empty feedback is only the clear of the output area (see showResult)
        if (messages.isEmpty()) {
            return;
        }
        this.feedbackMessages.addAll(messages);
        fireEvent(new FeedbackAddEvent(messages));
    }

    private void fireAll() {
        // order: repository -> file list -> selection -> edit state -> content
        this.fireEvent(new RepositoryChangeEvent());
        this.fireEvent(new FileListChangeEvent());
        this.fireEvent(new FileSelectedChangeEvent());
        this.fireEvent(new FileEditStateChangeEvent());
        this.fireEvent(new FileContentChangeEvent());
    }
}
