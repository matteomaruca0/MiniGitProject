package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface PreferencesControllerInterface {

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    // saves the changed preferences and returns the translated feedback for the user, also in case of errors
    String savePreferences(String language, String persistence);
}
