package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.application.controller.PreferencesController;
import ch.supsi.minigit.backend.application.controller.RepositoryController;
import ch.supsi.minigit.backend.application.controller.TranslationsController;
import ch.supsi.minigit.backend.application.interfaces.PreferencesControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsControllerInterface;
import ch.supsi.minigit.backend.business.entity.ExampleEntity;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.ExampleDao;

import java.util.List;
import java.util.ResourceBundle;

public class MiniGitControllerFacade {

    // this class implements the façade design pattern
    // it is the backend's façade
    // it aggregates all backend controllers published methods and provides a unique API to the frontend
    // that is, all frontend models refer to this controller for their requests

    private static MiniGitControllerFacade myself;

    private final PreferencesControllerInterface preferencesController;
    private final TranslationsControllerInterface translationsController;
    private final RepositoryControllerInterface repositoryController;

    protected MiniGitControllerFacade() {
        // loads the user preferences (the preferences file is created on the first start)
        this.preferencesController = PreferencesController.getInstance();
        this.translationsController = TranslationsController.getInstance();
        this.repositoryController = RepositoryController.getInstance();

        if (this.getPersistence().equals("database"))
            this.initPersistence();
    }

    private void initPersistence() {
        try {
            // Initializes JPA and connects to PostgreSQL Docker container (applies hbm2ddl.auto = update)
            JpaManager.getInstance();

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

    public String getLanguage() {
        return this.preferencesController.getLanguage();
    }

    public String getPersistence() {
        return this.preferencesController.getPersistence();
    }

    public List<String> getSupportedLanguages() {
        return this.preferencesController.getSupportedLanguages();
    }

    public List<String> getSupportedPersistences() {
        return this.preferencesController.getSupportedPersistences();
    }

    /**
     * @throws ch.supsi.minigit.backend.business.exceptions.PreferencesException if the language is not supported or cannot be saved
     */
    public void setLanguage(String language) {
        this.preferencesController.setLanguage(language);
    }

    /**
     * @throws ch.supsi.minigit.backend.business.exceptions.PreferencesException if the persistence is not supported or cannot be saved
     */
    public void setPersistence(String persistence) {
        this.preferencesController.setPersistence(persistence);
    }

    // TRANSLATIONS

    public String translate(String key, Object... arguments) {
        return this.translationsController.translate(key, arguments);
    }

    public String translate(MiniGitException exception) {
        return this.translationsController.translate(exception);
    }

    public ResourceBundle getResourceBundle() {
        return this.translationsController.getResourceBundle();
    }

    // REPOSITORY
    public void newRepository(String nameRepo){
        this.repositoryController.newRepository(nameRepo);
    }

    public void saveRepository(){
        this.repositoryController.saveRepository();
    }

}
