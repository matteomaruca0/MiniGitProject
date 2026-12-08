package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface PreferencesEventController extends EventController {

    void initialize(DialogView preferencesView);

    void showPreferences();

    void savePreferences(String language, String persistence);

}
