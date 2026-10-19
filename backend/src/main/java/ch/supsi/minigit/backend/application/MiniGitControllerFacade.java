package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.application.controller.CommandController;
import ch.supsi.minigit.backend.application.controller.PreferencesController;
import ch.supsi.minigit.backend.application.controller.RepositoryController;
import ch.supsi.minigit.backend.application.controller.TranslationsController;
import ch.supsi.minigit.backend.application.controller.FileController;
import ch.supsi.minigit.backend.application.interfaces.CommandControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.PreferencesControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.FileControllerInterface;
import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.RepositoryDataAccess;

import java.util.List;
import java.util.ResourceBundle;

public class MiniGitControllerFacade implements MiniGitControllerFacadeInterface {

    // this class implements the façade design pattern
    // it is the backend's façade
    // it aggregates all backend controllers published methods and provides a unique API to the frontend
    // that is, all frontend models refer to this controller for their requests

    private static MiniGitControllerFacade myself;

    private final PreferencesControllerInterface preferencesController;
    private final TranslationsControllerInterface translationsController;
    private final RepositoryControllerInterface repositoryController;
    private final CommandControllerInterface commandController;
    private final FileControllerInterface fileController;
    private final BackendVersionInfo versionInfo;


    protected MiniGitControllerFacade() {
        this.preferencesController = PreferencesController.getInstance();
        this.translationsController = TranslationsController.getInstance();
        this.commandController = CommandController.getInstance();
        this.versionInfo = new BackendVersionInfo();

        String startupPersistence = this.preferencesController.getPersistence();
        if (startupPersistence.equals("database"))
            this.initPersistence();

        this.repositoryController = RepositoryController.getInstance(
                new RepositoryDataAccess(startupPersistence));
        this.fileController = FileController.getInstance();
    }

    private void initPersistence() {
        try {
            // Initializes JPA and connects to PostgreSQL Docker container (applies hbm2ddl.auto = update)
            JpaManager.getInstance().getEntityManagerFactory();

            // Demonstrative save example:
//            ExampleDao exampleDao = new ExampleDao();
//            if (exampleDao.findAll().isEmpty()) {
//                exampleDao.save(new ExampleEntity(
//                        "Initial Example",
//                        "Demonstrative record created at application startup"
//                ));
//                System.out.println("[Backend] PostgreSQL database connected and example record created successfully in 'examples' table.");
//            } else {
//                System.out.println("[Backend] PostgreSQL database connected. Table 'examples' already populated.");
//            }
        } catch (Exception e) {
            System.err.println("[Backend] Unable to connect to PostgreSQL database: " + e.getMessage());
            System.err.println("[Backend] Ensure the Docker container is running with 'docker compose up -d'.");
        }
    }

    public static MiniGitControllerFacade getInstance() {
        if (myself == null) {
            myself = new MiniGitControllerFacade();
        }

        return myself;
    }

    // PREFERENCES

    @Override
    public String getLanguage() {
        return this.preferencesController.getLanguage();
    }

    @Override
    public String getPersistence() {
        return this.preferencesController.getPersistence();
    }

    @Override
    public List<String> getSupportedLanguages() {
        return this.preferencesController.getSupportedLanguages();
    }

    @Override
    public List<String> getSupportedPersistences() {
        return this.preferencesController.getSupportedPersistences();
    }

    @Override
    public void setLanguage(String language) {
        this.preferencesController.setLanguage(language);
    }

    @Override
    public void setPersistence(String persistence) {
        this.preferencesController.setPersistence(persistence);
    }

    // TRANSLATIONS

    @Override
    public String translate(String key, Object... arguments) {
        return this.translationsController.translate(key, arguments);
    }

    @Override
    public String translate(MiniGitException exception) {
        return this.translationsController.translate(exception);
    }

    @Override
    public ResourceBundle getResourceBundle() {
        return this.translationsController.getResourceBundle();
    }

    // COMMANDS

    @Override
    public CommandResult executeCommand(String commandLine, Client client) {
        return this.commandController.executeCommand(commandLine, client);
    }

    // REPOSITORY
    public void newRepository(String nameRepo){
        this.repositoryController.newRepository(nameRepo);
    }

    public void saveRepository(){
        this.repositoryController.saveRepository();
    }

    public String getApplicationName() {
        return this.versionInfo.getApplicationName();
    }

    public String getBackendVersion() {
        return this.versionInfo.getVersion();
    }

    public String getBackendBuildDate() {
        return this.versionInfo.getBuildDate();
    }

    // FILES

    @Override
    public void addFiles(String... names) {
        fileController.addFiles(names);
    }

    @Override
    public void removeFiles(String... names) {
        fileController.removeFiles(names);
    }

    @Override
    public List<FileItemDTO> listFiles(String... names) {
        return fileController.listFiles(names);
    }

    @Override
    public String readContent(String name) {
        return fileController.readContent(name);
    }

}
