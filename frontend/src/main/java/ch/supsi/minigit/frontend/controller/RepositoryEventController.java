package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.nio.file.Path;
import java.util.List;

public interface RepositoryEventController extends EventController {

    // the view that asks the name to save the repository as, the one that asks which saved repository to open
    // (dialogs in the GUI, questions in the CLI) and the views updated after the repository is created, opened or saved
    void initialize(DialogView saveRepoAsView, DialogView fileChooserView, List<DataView> views);

    void showSaveRepoAsDialog();

    void newRepository();

    void saveRepository();

    // overwrite: the user has confirmed to replace the repository already saved there
    void saveRepositoryAs(String repositoryInfo, boolean overwrite);

    void showFileChooserDialog();

    void openRepository(String repositoryInfo);

}
