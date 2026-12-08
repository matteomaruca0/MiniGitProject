package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.List;

public class QuitController implements QuitEventController {

    private final ApplicationEventHandler applicationModel;

    private final RepositoryEventHandler repositoryModel;

    private DialogView quitView;

    @Inject
    protected QuitController(MiniGitEventHandler model) {
        this.applicationModel = model;
        this.repositoryModel = model;
    }

    @Override
    public void initialize(DialogView quitView) {
        this.quitView = quitView;
    }

    @Override
    public void quit() {
        if (!this.repositoryModel.hasUnsavedChanges()) {
            this.confirmQuit();
            return;
        }

        this.quitView.show();
    }

    @Override
    public void confirmQuit() {
        this.applicationModel.quit();

        this.quitView.close();
    }

}
