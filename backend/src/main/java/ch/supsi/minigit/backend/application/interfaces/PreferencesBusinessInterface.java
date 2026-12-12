package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;

import java.util.List;

public interface PreferencesBusinessInterface {

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    void setLanguage(String language);

    void setPersistence(String persistence);

    boolean savePreferences(String language, String persistence);
}
