package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface PreferencesEventController extends EventController {

    // the view that asks the preferences (the dialog of the GUI or the questions of the CLI)
    void initialize(DialogView preferencesView);

    void showPreferences();

    void savePreferences(String language, String persistence);

}
