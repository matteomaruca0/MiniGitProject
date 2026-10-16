package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface PreferencesEventController extends EventController {

    // the view that asks the preferences (the dialog of the GUI or the questions of the CLI)
    // and the views updated after the preferences are saved
    void initialize(DialogView preferencesView, List<DataView> views);

    void showPreferences();

    void savePreferences(String language, String persistence);

}
