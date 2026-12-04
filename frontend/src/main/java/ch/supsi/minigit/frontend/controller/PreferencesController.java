package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.model.PreferencesEventHandler;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.List;

public class PreferencesController implements PreferencesEventController {

    private final PreferencesEventHandler preferencesModel;

    // the dialog of the GUI or the questions of the CLI
    private DialogView preferencesView;

    @Inject
    protected PreferencesController(PreferencesEventHandler preferencesModel) {
        this.preferencesModel = preferencesModel;
    }

    @Override
    public void initialize(DialogView preferencesView) {
        this.preferencesView = preferencesView;
    }

    @Override
    public void showPreferences() {
        // the dialog always opens with the current preferences
        this.preferencesView.show();
    }

    @Override
    public void savePreferences(String language, String persistence) {
        // the model saves the preferences and produces the feedback for the user (also in case of errors)
        this.preferencesModel.savePreferences(language, persistence);

        this.preferencesView.close();
    }
}
