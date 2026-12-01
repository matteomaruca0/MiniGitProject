package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.nio.file.Path;
import java.util.List;

public class RepositoryController implements RepositoryEventController {
    private final RepositoryEventHandler repositoryModel;

    private DialogView saveRepoAsView;
    private DialogView fileChooserView;

    private List<DataView> views;

    @Inject
    protected RepositoryController(RepositoryEventHandler repositoryModel) {
        this.repositoryModel = repositoryModel;
    }

    @Override
    public void initialize(DialogView saveRepoAsView, DialogView fileChooserView, List<DataView> views){
        this.fileChooserView = fileChooserView;
        this.saveRepoAsView = saveRepoAsView;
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
    public void saveRepository() {
        // a repository never saved does not know where to be saved: save behaves as save as
        if (this.repositoryModel.isOpenRepo() && !this.repositoryModel.isRepositorySaved()) {
            this.showSaveRepoAsDialog();
            return;
        }

        repositoryModel.saveRepository();

        this.views.forEach(DataView::update);
    }

    @Override
    public void saveRepositoryAs(String repositoryInfo, boolean overwrite) {
        repositoryModel.saveRepositoryAs(repositoryInfo, overwrite);

        this.saveRepoAsView.close();

        this.views.forEach(DataView::update);
    }

    @Override
    public void openRepository(String repositoryInfo) {
        this.repositoryModel.openRepository(repositoryInfo);

        this.views.forEach(DataView::update);
    }
}
