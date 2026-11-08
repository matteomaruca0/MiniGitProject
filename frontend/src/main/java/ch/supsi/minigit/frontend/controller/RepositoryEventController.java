package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;
import ch.supsi.minigit.frontend.view.CommitMessageView;

import java.nio.file.Path;
import java.util.List;

public interface RepositoryEventController extends EventController {

    // the view that asks the name of the new repository
    // and the views updated after the repository is created or saved
    void initialize(DialogView saveRepoAsView, DialogView fileChooserView, CommitMessageView commitMessageView,
                    List<DataView> views);

    void showSaveRepoAsDialog();

    void newRepository();

    void requestSaveRepository();
    void saveRepository(String commitMessage);

    void requestSaveRepositoryAs(String repositoryName);
    void saveRepositoryAs(String repositoryName, String commitMessage);

    void showFileChooserDialog();

    void openRepository(String repositoryInfo);

}
