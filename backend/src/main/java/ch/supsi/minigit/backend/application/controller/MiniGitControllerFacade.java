package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.*;
import ch.supsi.minigit.backend.application.interfaces.*;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import com.google.inject.Inject;

import java.util.*;

public class MiniGitControllerFacade implements MiniGitControllerFacadeInterface {

    private final PreferencesControllerInterface preferencesController;
    private final TranslationsControllerInterface translationsController;
    private final RepositoryControllerInterface repositoryController;
    private final CommandControllerInterface commandController;
    private final HelpControllerInterface helpController;
    private final FileControllerInterface fileController;
    private final VersionControllerInterface versionController;
    private final BranchControllerInterface branchController;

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
            jpaManager.getEntityManagerFactory();
        } catch (Exception e) {
            System.err.println("[Backend] Unable to connect to PostgreSQL database: " + e.getMessage());
            System.err.println("[Backend] Ensure the Docker container is running with 'docker compose up -d'.");
        }
    }

    @Override
    public PreferencesDTO getPreferences() {
        return this.preferencesController.getPreferences();
    }

    @Override
    public FeedbackDTO savePreferences(String language, String persistence) {
        return this.preferencesController.savePreferences(language, persistence);
    }

    @Override
    public FeedbackDTO getErrorsLoadingPreferences() {
        return this.preferencesController.getErrorsLoadingPreferences();
    }

    @Override
    public String translate(String key, Object... arguments) {
        return this.translationsController.translate(key, arguments);
    }

    @Override
    public TranslationsDTO getTranslations() {
        return this.translationsController.getTranslations();
    }

    @Override
    public FeedbackDTO executeCommand(String commandLine) {
        return this.commandController.executeCommand(commandLine);
    }

    @Override
    public List<String> getHelp() {
        return this.helpController.getHelp();
    }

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

    @Override
    public AboutInfoDTO getAboutInfo() {
        return this.versionController.getAboutInfo();
    }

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
    public void changeFileContent(FileContentDTO fileContentDTO) {
        fileController.changeFileContent(fileContentDTO);
    }

    @Override
    public FeedbackDTO saveFile(FileContentDTO fileContentDTO) {
        return fileController.saveFile(fileContentDTO);
    }

    @Override
    public FeedbackDTO resetFile(String name) {
        return fileController.resetFile(name);
    }

}
