package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

import java.util.List;

public interface PreferencesBusinessInterface {

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    List<MiniGitException> getErrorsLoadingPreferences();

    void setLanguage(String language);

    void setPersistence(String persistence);

    boolean savePreferences(String language, String persistence);
}
