package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryPersistenceBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.RepositoryService;

import java.util.List;
import java.util.Optional;

public class RepositoryController implements RepositoryControllerInterface {
    private static RepositoryController myself;

    private final RepositoryBusinessInterface repositoryModel;

    private final RepositoryPersistenceBusinessInterface repositoryService;

    private final TranslationsBusinessInterface translationsModel;

    // allows tests to use mocked models
    protected RepositoryController(RepositoryBusinessInterface repositoryModel,
                                   RepositoryPersistenceBusinessInterface repositoryService,
                                   TranslationsBusinessInterface translationsModel) {
        this.repositoryModel = repositoryModel;
        this.repositoryService = repositoryService;
        this.translationsModel = translationsModel;
    }

    public static RepositoryController getInstance(){
        if (myself == null)
            myself = new RepositoryController(RepositoryModel.getInstance(), RepositoryService.getInstance(),
                    TranslationsModel.getInstance());
        return myself;
    }

    //Method to create a new Repo
    @Override
    public String newRepository(){
        // the model does not create a new repository over the open one
        boolean created = this.repositoryModel.newRepository();
        return this.translationsModel.translate(created ? "repository.new.created" : "repository.error.alreadyOpen");
    }

    @Override
    public String saveRepository(){
        try {
            this.repositoryService.save();
            return this.translationsModel.translate("repository.save");
        } catch (MiniGitException e) {
            // no repository open, never saved, or an error of the persistence: the errors do not reach the frontend
            return this.translationsModel.translate(e);
        }
    }

    @Override
    public String saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        try {
            this.repositoryService.saveAs(repositoryInfo, overwrite);
            return this.translationsModel.translate("repository.save");
        } catch (MiniGitException e){
            return this.translationsModel.translate(e);
        }
    }

    @Override
    public String loadRepository(String repositoryInfo) {
        try {
            this.repositoryService.open(repositoryInfo);
            return this.translationsModel.translate("repository.load");
        } catch (MiniGitException e){
            return this.translationsModel.translate(e);
        }
    }

    @Override
    public boolean isOpenRepo() {
        return repositoryModel.getCurrentRepository() != null;
    }

    @Override
    public boolean isRepositorySaved() {
        return this.repositoryService.isRepositorySaved();
    }

    @Override
    public boolean repositoryExists(String repositoryInfo) {
        try {
            return this.repositoryService.repositoryExists(repositoryInfo);
        } catch (MiniGitException e) {
            // the persistence cannot tell: saving will give the feedback of the error
            return false;
        }
    }

    @Override
    public List<String> listSavedRepositories() {
        try {
            return this.repositoryService.listSavedRepositories();
        } catch (MiniGitException e) {
            return List.of();
        }
    }

    @Override
    public Optional<String> getCurrentRepositoryName() {
        return this.repositoryModel.getCurrentRepositoryName();
    }

    @Override
    public Optional<String> getCurrentBranchName() {
        return this.repositoryModel.getCurrentBranchName();
    }

    @Override
    public List<String> getCurrentBranchFileNames() {
        return this.repositoryModel.getCurrentBranchFileNames();
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.repositoryModel.hasUnsavedChanges();
    }

}
