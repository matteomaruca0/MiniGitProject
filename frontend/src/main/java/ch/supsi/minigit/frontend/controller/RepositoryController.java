package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;
import ch.supsi.minigit.frontend.view.CommitMessageView;

import java.util.List;

public class RepositoryController implements RepositoryEventController {
    private static RepositoryController myself;

    private final RepositoryEventHandler repositoryModel;

    private DialogView saveRepoAsView;
    private DialogView fileChooserView;
    private CommitMessageView commitMessageView;

    private List<DataView> views;

    protected RepositoryController() {
        this(MiniGitModel.getInstance());
    }

    protected RepositoryController(RepositoryEventHandler repositoryModel) {
        this.repositoryModel = repositoryModel;
    }

    public static RepositoryController getInstance(){
        if (myself == null)
            myself = new RepositoryController();

        return myself;
    }

    @Override
    public void initialize(DialogView saveRepoAsView, DialogView fileChooserView, CommitMessageView commitMessageView,
                           List<DataView> views){
        this.fileChooserView = fileChooserView;
        this.saveRepoAsView = saveRepoAsView;
        this.commitMessageView = commitMessageView;
        this.views = views;
    }

    @Override
    public void showSaveRepoAsDialog() {
        this.saveRepoAsView.update();
        this.saveRepoAsView.show();
    }

    @Override
    public void showFileChooserDialog() {
        this.fileChooserView.update();
        this.fileChooserView.show();
    }

    @Override
    public void newRepository() {
        repositoryModel.newRepository();

        this.views.forEach(DataView::update);
    }

    @Override
    public void requestSaveRepository() {
        this.commitMessageView.show(this::saveRepositoryWithMessage);
    }

    @Override
    public void saveRepository(String commitMessage) {
        repositoryModel.saveRepository(commitMessage);

        this.views.forEach(DataView::update);
    }

    private void saveRepositoryWithMessage(String commitMessage) {
        this.saveRepository(commitMessage);
    }

    @Override
    public void requestSaveRepositoryAs(String repositoryName) {
        this.commitMessageView.show(message -> this.saveRepositoryAs(repositoryName, message));
    }

    @Override
    public void saveRepositoryAs(String repositoryName, String commitMessage) {
        repositoryModel.saveRepositoryAs(repositoryName, commitMessage);

        this.saveRepoAsView.close();

        this.views.forEach(DataView::update);
    }

    @Override
    public void openRepository(String repositoryInfo) {
        this.repositoryModel.openRepository(repositoryInfo);

        this.views.forEach(DataView::update);
    }
}
