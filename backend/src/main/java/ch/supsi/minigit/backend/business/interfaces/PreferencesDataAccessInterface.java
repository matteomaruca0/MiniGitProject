package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;

import java.util.List;
import java.util.Properties;

public interface PreferencesDataAccessInterface {

    /**
     * Returns the user preferences as stored in the preferences file.
     * If the file does not exist it is created with the default preferences.
     *
     * @throws PreferencesException if the file cannot be read (e.g. corrupted) or created
     */
    Properties getPreferences();

    /**
     * @throws PreferencesException if the default preferences resource is missing or unreadable
     */
    Properties getDefaultPreferences();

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
    void savePreferences(Properties preferences);
}
