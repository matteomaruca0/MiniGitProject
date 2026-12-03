package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public class RepositoryController implements RepositoryEventController {
    private static RepositoryController myself;

    private final RepositoryEventHandler repositoryModel;

    private DialogView saveRepoAsView;
    private DialogView fileChooserView;

    protected RepositoryController() {
        this.repositoryModel = MiniGitModel.getInstance();
    }

    public static RepositoryController getInstance(){
        if (myself == null)
            myself = new RepositoryController();

        return myself;
    }

    @Override
    public void initialize(DialogView saveRepoAsView, DialogView fileChooserView){
        this.fileChooserView = fileChooserView;
        this.saveRepoAsView = saveRepoAsView;
    }

    //Show dialog
    @Override
    public void showSaveRepoAsDialog() {
        this.saveRepoAsView.show();
    }

    @Override
    public void showFileChooserDialog() {
        this.fileChooserView.show();
    }

    //Method called from commands
    @Override
    public void newRepository() {
        repositoryModel.newRepository();
    }

    @Override
    public void saveRepository() {
        // a repository never saved does not know where to be saved: save behaves as save as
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
