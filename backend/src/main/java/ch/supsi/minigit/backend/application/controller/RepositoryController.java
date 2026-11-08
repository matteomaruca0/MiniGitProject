package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.business.model.TranslationsModel;

import java.util.List;
import java.util.Optional;

public class RepositoryController implements RepositoryControllerInterface {
    private static RepositoryController myself;

    private final RepositoryBusinessInterface repositoryModel;

    private final TranslationsBusinessInterface translationsModel;

    // allows tests to use mocked models
    protected RepositoryController(RepositoryBusinessInterface repositoryModel, TranslationsBusinessInterface translationsModel) {
        this.repositoryModel = repositoryModel;
        this.translationsModel = translationsModel;
    }

    public static RepositoryController getInstance(){
        if (myself == null)
            myself = new RepositoryController(RepositoryModel.getInstance(), TranslationsModel.getInstance());
        return myself;
    }

    @Override
    public String saveRepositoryAs(String repositoryName, String commitMessage) {
        try {
            boolean savedAs = this.repositoryModel.saveRepositoryAs(repositoryName, commitMessage);
            return this.translationsModel.translate(savedAs ? "repository.save" : "repository.not.save");
        } catch (MiniGitException e){
            return this.translationsModel.translate(e);
        }
    }

    //Method to create a new Repo
    @Override
    public String newRepository(){
        // the model does not create a new repository over the open one
        boolean created = this.repositoryModel.newRepository();
        return this.translationsModel.translate(created ? "repository.new.created" : "repository.error.alreadyOpen");
    }

    @Override
    public String saveRepository(String commitMessage){
        try {
            if (this.repositoryModel.saveRepository(commitMessage))
                return this.translationsModel.translate("repository.save");

            // the persistence did not save the repository, without an error of its own
            return this.translationsModel.translate("persistence.error.save", this.repositoryModel.getCurrentRepositoryName().orElse(""));
        } catch (MiniGitException e) {
            // no repository open, or an error of the persistence: the errors do not reach the frontend
            return this.translationsModel.translate(e);
        }
    }

    @Override
    public boolean isOpenRepo() {
        return repositoryModel.getCurrentRepository() != null;
    }

    @Override
    public String loadRepository(String repositoryInfo) {
        try {
            if (this.repositoryModel.loadRepository(repositoryInfo))
                return this.translationsModel.translate("repository.load");

            return this.translationsModel.translate("repository.error.load");
        } catch (MiniGitException e){
            return this.translationsModel.translate(e);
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
