package ch.supsi.minigit.frontend.model;

import java.util.List;

public interface PreferencesEventHandler extends EventHandler {

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    void savePreferences(String language, String persistence);

}
