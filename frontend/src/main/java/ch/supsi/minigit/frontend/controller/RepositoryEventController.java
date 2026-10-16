package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface RepositoryEventController extends EventController {

    // the view that asks the name of the new repository
    // and the views updated after the repository is created or saved
    void initialize(DialogView newRepositoryView, List<DataView> views);

    void showNewRepoDialog();

    void createNewRepository(String repositoryName);

    void saveRepository();

}
