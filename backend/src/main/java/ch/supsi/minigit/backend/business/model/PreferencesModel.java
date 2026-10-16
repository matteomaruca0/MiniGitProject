package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.interfaces.PreferencesDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.properties.PreferencesPropertiesDataAccess;

import java.util.List;
import java.util.Objects;
import java.util.Properties;

public class PreferencesModel implements PreferencesBusinessInterface {

    public static final String LANGUAGE_KEY = "language";
    public static final String PERSISTENCE_KEY = "persistence";

    private static PreferencesModel myself;

    private final PreferencesDataAccessInterface preferencesDao;

    private final Properties defaultPreferences;
    private final List<String> supportedLanguages;
    private final List<String> supportedPersistences;

    private Properties userPreferences;

    protected PreferencesModel(PreferencesDataAccessInterface preferencesDao) {
        this.preferencesDao = preferencesDao;
        this.defaultPreferences = preferencesDao.getDefaultPreferences();
        this.supportedLanguages = List.copyOf(preferencesDao.getSupportedLanguages());
        this.supportedPersistences = List.copyOf(preferencesDao.getSupportedPersistences());

        // invalid or missing values fall back to the defaults
        Properties storedPreferences = this.loadStoredPreferences();
        this.userPreferences = new Properties();
        this.userPreferences.setProperty(LANGUAGE_KEY, this.validOrDefault(storedPreferences, LANGUAGE_KEY, this.supportedLanguages));
        this.userPreferences.setProperty(PERSISTENCE_KEY, this.validOrDefault(storedPreferences, PERSISTENCE_KEY, this.supportedPersistences));

        // only the corrupted values are corrected in the file, the valid ones are kept
        if (this.isCorrupted(storedPreferences)) {
            this.repairStoredPreferences();
        }
    }

    public static PreferencesModel getInstance() {
        if (myself == null) {
            myself = new PreferencesModel(PreferencesPropertiesDataAccess.getInstance());
        }

        return myself;
    }

    @Override
    public String getLanguage() {
        return this.userPreferences.getProperty(LANGUAGE_KEY);
    }

    @Override
    public String getPersistence() {
        return this.userPreferences.getProperty(PERSISTENCE_KEY);
    }

    @Override
    public List<String> getSupportedLanguages() {
        return this.supportedLanguages;
    }

    @Override
    public List<String> getSupportedPersistences() {
        return this.supportedPersistences;
    }

    @Override
    public void setLanguage(String language) {
        this.setPreference(LANGUAGE_KEY, language, this.supportedLanguages, "preferences.error.unsupportedLanguage");
    }

    @Override
    public void setPersistence(String persistence) {
        this.setPreference(PERSISTENCE_KEY, persistence, this.supportedPersistences, "preferences.error.unsupportedPersistence");
    }

    @Override
    public boolean savePreferences(String language, String persistence) {
        boolean languageChanged = !Objects.equals(language, this.getLanguage());
        boolean persistenceChanged = !Objects.equals(persistence, this.getPersistence());

        // only the changed preferences are written to the preferences file
        if (languageChanged) {
            this.setLanguage(language);
        }
        if (persistenceChanged) {
            this.setPersistence(persistence);
        }

        return languageChanged || persistenceChanged;
    }

    // returns null if the preferences file cannot be read (e.g. corrupted)
    private Properties loadStoredPreferences() {
        try {
            return this.preferencesDao.getPreferences();
        } catch (PreferencesException e) {
            // a corrupted or unreadable preferences file must not stop the application: the defaults are used
            return null;
        }
    }

    private boolean isCorrupted(Properties storedPreferences) {
        return storedPreferences == null
                || !this.getLanguage().equals(storedPreferences.getProperty(LANGUAGE_KEY))
                || !this.getPersistence().equals(storedPreferences.getProperty(PERSISTENCE_KEY));
    }

    private void repairStoredPreferences() {
        try {
            this.preferencesDao.savePreferences(this.userPreferences);
        } catch (PreferencesException e) {
            // the file cannot be written: the application keeps working with the corrected values in memory
        }
    }

    private String validOrDefault(Properties preferences, String key, List<String> supportedValues) {
        String value = preferences == null ? null : preferences.getProperty(key);

        if (value != null && supportedValues.contains(value.trim())) {
            return value.trim();
        }

        return this.defaultPreferences.getProperty(key);
    }

    private void setPreference(String key, String value, List<String> supportedValues, String unsupportedValueMessageKey) {
        if (value == null || !supportedValues.contains(value)) {
            throw new PreferencesException(unsupportedValueMessageKey, value, String.join(", ", supportedValues));
        }

        Properties updatedPreferences = new Properties();
        updatedPreferences.putAll(this.userPreferences);
        updatedPreferences.setProperty(key, value);

        // the current preferences are updated only if the new ones have been saved
        this.preferencesDao.savePreferences(updatedPreferences);
        this.userPreferences = updatedPreferences;
    }
}
