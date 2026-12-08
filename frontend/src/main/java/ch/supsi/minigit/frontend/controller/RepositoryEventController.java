package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public interface RepositoryEventController extends EventController {

    void initialize(DialogView fileChooserView, DialogView newRepositoryView);

    void showSaveRepoAsDialog();

    void newRepository();

    void saveRepository();

    void saveRepositoryAs(String repositoryInfo, boolean overwrite);

    void showFileChooserDialog();

    void openRepository(String repositoryInfo);

}
