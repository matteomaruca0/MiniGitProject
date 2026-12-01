package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.List;

// user story 4: the program always quits, but asks the user before losing the unsaved changes
public class QuitController implements QuitEventController {

    private final ApplicationEventHandler applicationModel;

    private final RepositoryEventHandler repositoryModel;

    // the dialog of the GUI or the question of the CLI
    private DialogView quitView;

    private List<DataView> views;

    // the same model through its handlers: the tests use a mocked model
    @Inject
    protected QuitController(MiniGitEventHandler model) {
        this.applicationModel = model;
        this.repositoryModel = model;
    }

    @Override
    public void initialize(DialogView quitView, List<DataView> views) {
        this.quitView = quitView;
        this.views = views;
    }

    @Override
    public void quit() {
        if (!this.repositoryModel.hasUnsavedChanges()) {
            this.confirmQuit();
            return;
        }

        // the view confirms with the confirm quit command, or does nothing to go back to the application
        this.quitView.update();
        this.quitView.show();
    }

    @Override
    public void confirmQuit() {
        this.applicationModel.quit();

        this.quitView.close();

        // then update your views
        this.views.forEach(DataView::update);
    }

}
