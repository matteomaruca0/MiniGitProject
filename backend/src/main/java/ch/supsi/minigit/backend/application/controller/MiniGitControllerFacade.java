package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.TranslationsDTO;
import ch.supsi.minigit.backend.application.interfaces.*;
import ch.supsi.minigit.backend.application.dto.AboutInfoDTO;
import ch.supsi.minigit.backend.application.dto.PreferencesDTO;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import com.google.inject.Inject;

import java.util.*;

public class MiniGitControllerFacade implements MiniGitControllerFacadeInterface {

    // this class implements the façade design pattern
    // it is the backend's façade
    // it aggregates all backend controllers published methods and provides a unique API to the frontend
    // that is, all frontend models refer to this controller for their requests

    private final PreferencesControllerInterface preferencesController;
    private final TranslationsControllerInterface translationsController;
    private final RepositoryControllerInterface repositoryController;
    private final CommandControllerInterface commandController;
    private final HelpControllerInterface helpController;
    private final FileControllerInterface fileController;
    private final VersionControllerInterface versionController;
    private final BranchControllerInterface branchController;

    // the controllers are singletons (see BackendDiModule): the repository controller and the command handler
    // share the single repository model, which saves the repositories with the persistence of the preferences at startup
    @Inject
    protected MiniGitControllerFacade(PreferencesControllerInterface preferencesController,
                                      TranslationsControllerInterface translationsController,
                                      RepositoryControllerInterface repositoryController,
                                      CommandControllerInterface commandController,
                                      HelpControllerInterface helpController,
                                      VersionControllerInterface versionController,
                                      FileControllerInterface fileController,
                                      BranchControllerInterface branchController,
                                      JpaManager jpaManager) {
        this.preferencesController = preferencesController;
        this.translationsController = translationsController;
        this.repositoryController = repositoryController;
        this.commandController = commandController;
        this.helpController = helpController;
        this.versionController = versionController;
        this.fileController = fileController;
        this.branchController = branchController;

        String startupPersistence = this.preferencesController.getPreferences().persistence();
        if (startupPersistence.equals("database"))
            this.initPersistence(jpaManager);
    }

    private void initPersistence(JpaManager jpaManager) {
        try {
            // Initializes JPA and connects to PostgreSQL Docker container (applies hbm2ddl.auto = update)
            jpaManager.getEntityManagerFactory();
        } catch (Exception e) {
            System.err.println("[Backend] Unable to connect to PostgreSQL database: " + e.getMessage());
            System.err.println("[Backend] Ensure the Docker container is running with 'docker compose up -d'.");
        }
    }

    // PREFERENCES

    @Override
    public PreferencesDTO getPreferences() {
        return this.preferencesController.getPreferences();
    }

    @Override
    public FeedbackDTO savePreferences(String language, String persistence) {
        return this.preferencesController.savePreferences(language, persistence);
    }

    // TRANSLATIONS
    @Override
    public String translate(String key, Object... arguments) {
        return this.translationsController.translate(key, arguments);
    }

    @Override
    public TranslationsDTO getResourceBundle() {
        ResourceBundle resourceBundle = this.translationsController.getResourceBundle();
        Map<String, String> map = new HashMap<>();
        for (String key : resourceBundle.keySet())
            map.put(key, resourceBundle.getString(key));
        return new TranslationsDTO(this.getPreferences().language(), map);
    }

    // COMMANDS

    // the client of the command line stays in the backend: the frontend chooses the method of its client

    @Override
    public FeedbackDTO executeCommand(String commandLine) {
        return this.commandController.executeCommand(commandLine);
    }

    // HELP

    @Override
    public List<String> getHelp() {
        return this.helpController.getHelp();
    }

    // REPOSITORY
    @Override
    public FeedbackDTO newRepository(){
        return this.repositoryController.newRepository();
    }

    @Override
    public FeedbackDTO saveRepository(){
        return this.repositoryController.saveRepository();
    }

    @Override
    public FeedbackDTO saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        return this.repositoryController.saveRepositoryAs(repositoryInfo, overwrite);
    }

    @Override
    public boolean isOpenRepo() {
        return repositoryController.isOpenRepo();
    }

    @Override
    public FeedbackDTO loadRepository(String repositoryInfo) {
        return this.repositoryController.loadRepository(repositoryInfo);
    }

    @Override
    public boolean isRepositorySaved() {
        return this.repositoryController.isRepositorySaved();
    }

    @Override
    public boolean repositoryExists(String repositoryInfo) {
        return this.repositoryController.repositoryExists(repositoryInfo);
    }

    @Override
    public List<String> listSavedRepositories() {
        return this.repositoryController.listSavedRepositories();
    }

    @Override
    public Optional<String> getCurrentRepositoryName() {
        return this.repositoryController.getCurrentRepositoryName();
    }

    @Override
    public Optional<String> getCurrentBranchName() {
        return this.repositoryController.getCurrentBranchName();
    }

    @Override
    public List<String> getCurrentBranchFileNames() {
        return this.repositoryController.getCurrentBranchFileNames();
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.repositoryController.hasUnsavedChanges();
    }

    // BRANCHES
    @Override
    public FeedbackDTO checkoutNewBranch(String branchName){
        return this.branchController.checkoutNewBranch(branchName);
    }

    @Override
    public FeedbackDTO checkoutBranch(String branchName) {
        return this.branchController.checkoutBranch(branchName);
    }

    @Override
    public List<String> listBranches() {
        return this.branchController.listBranches();
    }

    // VERSION INFO

    @Override
    public AboutInfoDTO getAboutInfo() {
        return this.versionController.getAboutInfo();
    }

    // FILES
    @Override
    public FeedbackDTO addFiles(String... names) {
        return fileController.addFiles(names);
    }

    @Override
    public FeedbackDTO removeFiles(String... names) {
        return fileController.removeFiles(names);
    }

    @Override
    public Optional<String> readContent(String name) {
        return fileController.readContent(name);
    }

    @Override
    public void changeFileContent(String name, String content) {
        fileController.changeFileContent(name, content);
    }

    @Override
    public FeedbackDTO saveFile(String name, String content) {
        return fileController.saveFile(name, content);
    }

    @Override
    public FeedbackDTO resetFile(String name) {
        return fileController.resetFile(name);
    }

}
