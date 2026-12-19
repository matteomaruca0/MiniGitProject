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

    final private MiniGitControllerFacadeInterface backend;

    final private ClientVersionInfoInterface clientVersion;

    private ResourceBundle resourceBundle;

    private String currentCommand;

    private List<String> currentCommandOutput = List.of();

    private boolean quitting;

    private String selectedFile;

    private String editedFile;

    private String editedContent;

    private final List<String> feedbackMessages = new ArrayList<>();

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
        return this.backend.getHelp();
    }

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

    @Override
    public List<String> getCurrentBranchFiles() {
        return this.backend.getCurrentBranchFileNames();
    }

    @Override
    public void selectFile(String fileName) {
        if (!Objects.equals(fileName, this.editedFile) && this.exitEditMode() == FeedbackType.ERROR) {
            return;
        }
        this.selectedFile = fileName;

        fireEvent(new FileSelectedChangeEvent());
        fireEvent(new FileContentChangeEvent());
    }

    @Override
    public Optional<String> getSelectedFile() {
        return Optional.ofNullable(this.selectedFile)
                .filter(this.getCurrentBranchFiles()::contains);
    }

    @Override
    public Optional<String> getSelectedFileContent() {
        return this.getSelectedFile().flatMap(this.backend::readContent);
    }

    @Override
    public void createFile(String fileName) {
        FeedbackDTO feedbackDTO = this.backend.addFiles(fileName);


        if (feedbackDTO.feedbackType() == FeedbackType.INFO) {
            if (this.getCurrentBranchFiles().contains(fileName)) {
                fireEvent(new FileListChangeEvent());
                this.selectFile(fileName);
            }
        }

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public void editFile() {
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
            this.backend.changeFileContent(new FileContentDTO(fileName, content));
        });

        if (wasUnsaved != this.hasUnsavedEdits()) {
            fireEvent(new FileEditStateChangeEvent());
        }
    }

    @Override
    public boolean hasUnsavedEdits() {
        return this.getEditedFile()
                .flatMap(this.backend::readContent)
                .map(savedContent -> !Objects.equals(this.editedContent, savedContent))
                .orElse(false);
    }

    @Override
    public void saveFile() {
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
        this.getSelectedFile().ifPresent(fileName -> {
            FeedbackDTO feedbackDTO = this.backend.removeFiles(fileName);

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

    @Override
    public void quit() {
        this.quitting = true;
        this.fireEvent(new QuitEvent());
    }

    @Override
    public boolean isQuitting() {
        return this.quitting;
    }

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

    @Override
    public List<String> getFeedbackMessages() {
        return List.copyOf(this.feedbackMessages);
    }

    @Override
    public String getLanguage() {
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
        FeedbackDTO feedbackDTO = this.backend.savePreferences(language, persistence);

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public void showPreferencesLoadingFeedback() {
        FeedbackDTO feedbackDTO = this.backend.getErrorsLoadingPreferences();

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public boolean isOpenRepo() {
        return backend.isOpenRepo();
    }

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
        if (this.exitEditMode() == FeedbackType.ERROR) {
            return;
        }

        FeedbackDTO feedbackDTO = this.backend.newRepository();
        if (feedbackDTO.feedbackType() == FeedbackType.INFO)
            this.fireAll();

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public void saveRepository() {
        FeedbackDTO feedbackDTO = this.backend.saveRepository();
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

    @Override
    public void openRepository(String repositoryInfo) {
        if (this.exitEditMode() == FeedbackType.ERROR) {
            return;
        }

        FeedbackDTO feedbackDTO = this.backend.loadRepository(repositoryInfo);

        if (feedbackDTO.feedbackType() == FeedbackType.INFO)
            this.fireAll();

        this.addFeedbackMessage(feedbackDTO.messages());
    }

    @Override
    public String getApplicationName() {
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

    private void addFeedbackMessage(List<String> messages){
        // nothing to show: no event, an empty feedback is only the clear of the output area (see showResult)
        if (messages.isEmpty()) {
            return;
        }
        this.feedbackMessages.addAll(messages);
        fireEvent(new FeedbackAddEvent(messages));
    }

    private void fireAll() {
        this.fireEvent(new RepositoryChangeEvent());
        this.fireEvent(new FileListChangeEvent());
        this.fireEvent(new FileSelectedChangeEvent());
        this.fireEvent(new FileEditStateChangeEvent());
        this.fireEvent(new FileContentChangeEvent());
    }
}
