package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.PreferencesEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.List;

public class PreferencesController implements PreferencesEventController {

    private final PreferencesEventHandler preferencesModel;

    // the dialog of the GUI or the questions of the CLI
    private DialogView preferencesView;

    private List<DataView> views;

    @Inject
    protected PreferencesController(PreferencesEventHandler preferencesModel) {
        this.preferencesModel = preferencesModel;
    }

    @Override
    public void initialize(DialogView preferencesView, List<DataView> views) {
        this.preferencesView = preferencesView;
        this.views = views;
    }

    @Override
    public void showPreferences() {
        // the dialog always opens with the current preferences
        this.preferencesView.update();
        this.preferencesView.show();
    }

    @Override
    public void savePreferences(String language, String persistence) {
        // the model saves the preferences and produces the feedback for the user (also in case of errors)
        this.preferencesModel.savePreferences(language, persistence);

        this.preferencesView.close();

        // then update your views
        this.views.forEach(DataView::update);
    }

}
