package ch.supsi.minigit.frontend.controller;

public interface PreferencesEventController extends EventController {

    void showPreferences();

    void savePreferences(String language, String persistence);

}
