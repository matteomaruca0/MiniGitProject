package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface RepositoryEventController extends EventController {

    // the view that asks the name of the new repository
    // and the views updated after the repository is created or saved
    void initialize(DialogView fileChooserView, DialogView newRepositoryView);

    void showSaveRepoAsDialog();

    void newRepository();

    void saveRepository();

    // overwrite: the user has confirmed to replace the repository already saved there
    void saveRepositoryAs(String repositoryInfo, boolean overwrite);

    void showFileChooserDialog();

    void openRepository(String repositoryInfo);

}
