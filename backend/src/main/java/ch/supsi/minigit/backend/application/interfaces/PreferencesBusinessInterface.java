package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;

import java.util.List;

public interface PreferencesBusinessInterface {

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    /**
     * Saves the given language, applied at the next start.
     *
     * @throws PreferencesException if the language is not supported or the preferences cannot be saved
     */
    void setLanguage(String language);

    /**
     * Saves the given persistence layer, applied at the next start.
     *
     * @throws PreferencesException if the persistence is not supported or the preferences cannot be saved
     */
    void setPersistence(String persistence);

    /**
     * Saves only the given preferences that differ from the current ones, applied at the next start.
     * After an error the following preferences are not saved.
     *
     * @return false if both preferences are the current ones, so nothing has been saved
     * @throws PreferencesException if a changed preference is not supported or the preferences cannot be saved
     */
    boolean savePreferences(String language, String persistence);
}
