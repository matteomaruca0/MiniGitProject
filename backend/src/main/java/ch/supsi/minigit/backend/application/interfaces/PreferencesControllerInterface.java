package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface PreferencesControllerInterface {

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    void setLanguage(String language);

    void setPersistence(String persistence);
}
