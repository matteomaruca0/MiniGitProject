package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;

import java.util.List;
import java.util.Map;

public interface PreferencesDataAccessInterface {

    /**
     * Returns the user preferences as stored in the preferences file, by key (e.g. language).
     * If the file does not exist it is created with the default preferences.
     *
     * @throws PreferencesException if the file cannot be read (e.g. corrupted) or created
     */
    Map<String, String> getPreferences();

    /**
     * @throws PreferencesException if the default preferences resource is missing or unreadable
     */
    Map<String, String> getDefaultPreferences();

    /**
     * @throws PreferencesException if the supported languages resource is missing or unreadable
     */
    List<String> getSupportedLanguages();

    /**
     * @throws PreferencesException if the supported persistences resource is missing or unreadable
     */
    List<String> getSupportedPersistences();

    /**
     * Writes the given preferences to the preferences file, creating its folder if missing.
     *
     * @throws PreferencesException if the file cannot be written
     */
    void savePreferences(Map<String, String> preferences);
}
