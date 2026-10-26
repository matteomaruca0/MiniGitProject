package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.interfaces.CommandResultInterface;
import ch.supsi.minigit.backend.application.controller.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

public class MiniGitModel extends AbstractModel implements MiniGitEventHandler {

    private static MiniGitModel myself;

    // the backend is used only through the interface of its facade
    final private MiniGitControllerFacadeInterface backend;

    private String currentCommand;

    private List<String> currentCommandOutput = List.of();

    private boolean outputCleared;

    private boolean preferencesRequested;

    private boolean helpRequested;

    private boolean aboutRequested;

    private final Map<String, String> fileContents = new LinkedHashMap<>();

    // messages for the user feedback area, in the order they were produced
    private final List<String> feedbackMessages = new ArrayList<>();

    protected MiniGitModel() {
        // the backend loads the preferences when it is created: the language and the persistence are applied at startup
        this(MiniGitControllerFacade.getInstance());
    }

    // allows tests to use a mocked backend
    protected MiniGitModel(MiniGitControllerFacadeInterface backend) {
        super();
        this.backend = backend;
        this.initDefaultFiles();
    }

    //Mock data
    public void initDefaultFiles() {
        fileContents.clear();
        fileContents.put("README.md", "# Git Clone\n\nA simple git simulator project.\n");
        fileContents.put("src/Main.java", "package ch.supsi.minigit;\n\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello Git!\");\n    }\n}\n");
        fileContents.put("src/utils/Helper.java", "package ch.supsi.minigit.utils;\n\npublic class Helper {\n    public static String getVersion() {\n        return \"1.0.0\";\n    }\n}\n");
        fileContents.put(".gitignore", "target/\n*.class\n.DS_Store\n*.log\n");
    }


    public static MiniGitModel getInstance() {
        if (myself == null) {
            myself = new MiniGitModel();
        }

        return myself;
    }

    public String getFileContent(String path) {
        return fileContents.getOrDefault(path, "");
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
        return this.outputCleared;
    }

    @Override
    public boolean hasRequestedPreferences() {
        return this.preferencesRequested;
    }

    @Override
    public boolean hasRequestedHelp() {
        return this.helpRequested;
    }

    @Override
    public boolean hasRequestedAbout() {
        return this.aboutRequested;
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

    //TODO ask if has to be used
    @Override
    public boolean save() { //Dont know how to use
        return false;
    }

    @Override
    public boolean isOpenRepo() {
        return backend.isOpenRepo();
    }

    // COMMANDS
    @Override
    public void executeCommand(String command) {
        this.showResult(command, this.backend.executeGuiCommand(command));
    }

    @Override
    public void executeCliCommand(String command) {
        this.showResult(command, this.backend.executeCliCommand(command));
    }

    // the backend parses and executes the command, its output (already translated) goes to the feedback area
    private void showResult(String command, CommandResultInterface result) {
        this.currentCommand = command;
        this.currentCommandOutput = result.output();
        this.outputCleared = result.clearsOutput();
        this.preferencesRequested = result.opensPreferences();
        this.helpRequested = result.opensHelp();
        this.aboutRequested = result.opensAbout();

        if (this.outputCleared) {
            this.feedbackMessages.clear();
        }
        this.feedbackMessages.addAll(this.currentCommandOutput);
    }

    @Override
    public void newRepository() {
        // the backend creates the repository and gives the feedback for the user, also in case of errors
        this.feedbackMessages.add(this.backend.newRepository());
    }

    @Override
    public void saveRepository() {
        // the backend saves the repository and gives the feedback for the user, also in case of errors
        this.feedbackMessages.add(this.backend.saveRepository());
    }

    @Override
    public void saveRepositoryAs(String repositoryName) {
        this.feedbackMessages.add(this.backend.saveRepositoryAs(repositoryName));
    }

    @Override
    public String getNameRepo() {
        Optional<String> nameCurrentRepo = this.backend.getCurrentRepositoryName();
        return nameCurrentRepo.orElse(null);
        //TODO refactor, doesnt know how to manage the second case
    }

    //Open repo method
    @Override
    public void openRepository(String repositoryInfo) {
        this.feedbackMessages.add(this.backend.loadRepository(repositoryInfo));
    }

    @Override
    public List<String> getListRepositories() {
        return this.backend.listRepositories();
    }


}