package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public class RepositoryController implements RepositoryEventController {
    private static RepositoryController myself;

    private final RepositoryEventHandler repositoryModel;

    private DialogView newRepoView;

    private List<DataView> views;

    protected RepositoryController() {
        this.repositoryModel = MiniGitModel.getInstance();
    }

    public static RepositoryController getInstance(){
        if (myself == null)
            myself = new RepositoryController();

        return myself;
    }

    @Override
    public void initialize(DialogView newRepoView, List<DataView> views){
        this.newRepoView = newRepoView;
        this.views = views;
    }

    @Override
    public void showNewRepoDialog() {
        this.newRepoView.update();
        this.newRepoView.show();
    }

    @Override
    public void createNewRepository(String repositoryName) {
        repositoryModel.createNewRepository(repositoryName);

        this.newRepoView.close();

        this.views.forEach(DataView::update);
    }

    @Override
    public void saveRepository() {
        repositoryModel.saveRepository();

        this.views.forEach(DataView::update);
    }
}
