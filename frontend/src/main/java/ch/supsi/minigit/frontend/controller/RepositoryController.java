package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

public class RepositoryController implements RepositoryEventController {
    private final RepositoryEventHandler repositoryModel;

    private DialogView saveRepoAsView;
    private DialogView fileChooserView;

    @Inject
    protected RepositoryController(RepositoryEventHandler repositoryModel) {
        this.repositoryModel = repositoryModel;
    }

    @Override
    public void initialize(DialogView saveRepoAsView, DialogView fileChooserView){
        this.fileChooserView = fileChooserView;
        this.saveRepoAsView = saveRepoAsView;
    }

    @Override
    public void showSaveRepoAsDialog() {
        this.saveRepoAsView.show();
    }

    @Override
    public void showFileChooserDialog() {
        this.fileChooserView.show();
    }

    @Override
    public void newRepository() {
        repositoryModel.newRepository();
    }

    @Override
    public void saveRepository() {
        if (this.repositoryModel.isOpenRepo() && !this.repositoryModel.isRepositorySaved()) {
            this.showSaveRepoAsDialog();
            return;
        }

        repositoryModel.saveRepository();
    }

    @Override
    public void saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        repositoryModel.saveRepositoryAs(repositoryInfo, overwrite);

        this.saveRepoAsView.close();
    }

    @Override
    public void openRepository(String repositoryInfo) {
        this.repositoryModel.openRepository(repositoryInfo);
    }
}
