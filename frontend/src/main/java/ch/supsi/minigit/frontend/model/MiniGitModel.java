package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;

public class MiniGitModel extends AbstractModel implements CommandEventHandler, ApplicationEventHandler, PreferencesEventHandler,
        TranslationsEventHandler, FeedbackEventHandler, RepositoryEventHandler {

    private static MiniGitModel myself;

    final private MiniGitControllerFacadeInterface backend;

    private String currentCommand;

    private final Map<String, String> fileContents = new LinkedHashMap<>();

    // messages for the user feedback area, in the order they were produced
    private final List<String> feedbackMessages = new ArrayList<>();

    protected MiniGitModel() {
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
        boolean languageChanged = !Objects.equals(language, this.getLanguage());
        boolean persistenceChanged = !Objects.equals(persistence, this.getPersistence());

        if (!languageChanged && !persistenceChanged) {
            this.feedbackMessages.add(this.translate("preferences.unchanged"));
            return;
        }

        try {
            // only the changed preferences are written to the preferences file
            if (languageChanged) {
                this.backend.setLanguage(language);
            }
            if (persistenceChanged) {
                this.backend.setPersistence(persistence);
            }

            // the preferences are cold reloaded: the running application keeps using the old ones
            this.feedbackMessages.add(this.translate("preferences.saved"));
        } catch (PreferencesException e) {
            this.feedbackMessages.add(this.backend.translate(e));
        }
    }

    @Override
    public boolean save() { //Dont know how to use
        return false;
    }

    @Override
    public boolean isOpenRepo() {
        return backend.isOpenRepo();
    }

    @Override
    public void executeCommand(String command) {
        this.currentCommand = command;

        // do whatever is needed to parse, interpret, and execute the user command
        // ...
    }

    @Override
    public void createNewRepository(String nameRepository) {
        boolean result = backend.newRepository(nameRepository);

        if (result)
            this.feedbackMessages.add(this.translate("repository.new.created"));
        else
            this.feedbackMessages.add(this.translate(""));
    }

    @Override
    public void saveRepository() {
        boolean result = backend.saveRepository();

        if (result)
            this.feedbackMessages.add(this.translate("repository.save"));
        else
            this.feedbackMessages.add(this.translate(""));
    }
}