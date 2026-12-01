package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.*;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import com.google.inject.Inject;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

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

        String startupPersistence = this.preferencesController.getPersistence();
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
    public String savePreferences(String language, String persistence) {
        return this.preferencesController.savePreferences(language, persistence);
    }

    // TRANSLATIONS
    @Override
    public String translate(String key, Object... arguments) {
        return this.translationsController.translate(key, arguments);
    }

    @Override
    public ResourceBundle getResourceBundle() {
        return this.translationsController.getResourceBundle();
    }

    // COMMANDS

    // the client of the command line stays in the backend: the frontend chooses the method of its client

    @Override
    public List<String> executeCommand(String commandLine) {
        return this.commandController.executeCommand(commandLine);
    }

    @Override
    public List<String> executeCliCommand(String commandLine) {
        return this.commandController.executeCliCommand(commandLine);
    }

    // HELP

    @Override
    public List<String> getHelp() {
        return this.helpController.getHelp();
    }

    @Override
    public List<String> getCliMenu() {
        return this.helpController.getCliMenu();
    }

    @Override
    public List<String> getRepositoryHelp() {
        return this.helpController.getRepositoryHelp();
    }

    // REPOSITORY
    @Override
    public String newRepository(){
        return this.repositoryController.newRepository();
    }

    @Override
    public String saveRepository(){
        return this.repositoryController.saveRepository();
    }

    @Override
    public String saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        return this.repositoryController.saveRepositoryAs(repositoryInfo, overwrite);
    }

    @Override
    public boolean isOpenRepo() {
        return repositoryController.isOpenRepo();
    }

    @Override
    public String loadRepository(String repositoryInfo) {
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
    public List<String> checkoutNewBranch(String branchName){
        return this.branchController.checkoutNewBranch(branchName);
    }

    @Override
    public String checkoutBranch(String branchName) {
        return this.branchController.checkoutBranch(branchName);
    }

    @Override
    public List<String> listBranches() {
        return this.branchController.listBranches();
    }

    @Override
    public BranchStatusDTO branchStatus() {
        return this.branchController.branchStatus();
    }

    // VERSION INFO

    @Override
    public String getApplicationName() {
        return this.versionController.getApplicationName();
    }

    @Override
    public String getBackendVersion() {
        return this.versionController.getVersion();
    }

    @Override
    public Instant getBackendBuildDate() {
        return this.versionController.getBuildDate();
    }

    @Override
    public List<String> getDevelopers() {
        return this.versionController.getDevelopers();
    }

    // FILES

    @Override
    public String addFiles(String... names) {
        return fileController.addFiles(names);
    }

    @Override
    public String removeFiles(String... names) {
        return fileController.removeFiles(names);
    }

    @Override
    public List<FileItemDTO> listFiles(String... names) {
        return fileController.listFiles(names);
    }

    @Override
    public String readContent(String name) {
        return fileController.readContent(name);
    }

    @Override
    public void changeFileContent(String name, String content) {
        fileController.changeFileContent(name, content);
    }

    @Override
    public boolean saveFileContent(SaveFileRequest request) {
        return fileController.saveFileContent(request);
    }

    @Override
    public void resetFileContent(String name) {
        fileController.resetFileContent(name);
    }

    @Override
    public String saveFile(String name, String content) {
        return fileController.saveFile(name, content);
    }

    @Override
    public String resetFile(String name) {
        return fileController.resetFile(name);
    }

}
