package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.interfaces.PreferencesDataAccessInterface;
import com.google.inject.Inject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PreferencesModel implements PreferencesBusinessInterface {

    public static final String LANGUAGE_KEY = "language";
    public static final String PERSISTENCE_KEY = "persistence";

    private final PreferencesDataAccessInterface preferencesDao;

    private final Map<String, String> defaultPreferences;
    private final List<String> supportedLanguages;
    private final List<String> supportedPersistences;

    private final List<MiniGitException> loadErrorsList;

    private Map<String, String> userPreferences;

    @Inject
    protected PreferencesModel(PreferencesDataAccessInterface preferencesDao) {
        this.preferencesDao = preferencesDao;
        this.defaultPreferences = preferencesDao.getDefaultPreferences();
        this.supportedLanguages = List.copyOf(preferencesDao.getSupportedLanguages());
        this.supportedPersistences = List.copyOf(preferencesDao.getSupportedPersistences());
        this.loadErrorsList = new ArrayList<>();

        Map<String, String> storedPreferences = this.loadStoredPreferences();
        this.userPreferences = Map.of(
                LANGUAGE_KEY, this.validOrDefault(storedPreferences, LANGUAGE_KEY, this.supportedLanguages,
                        "preferences.error.unsupportedLanguage"),
                PERSISTENCE_KEY, this.validOrDefault(storedPreferences, PERSISTENCE_KEY, this.supportedPersistences,
                        "preferences.error.unsupportedPersistence"));

        if (this.isCorrupted(storedPreferences)) {
            this.repairStoredPreferences();
        }
    }

    @Override
    public String getLanguage() {
        return this.userPreferences.get(LANGUAGE_KEY);
    }

    @Override
    public String getPersistence() {
        return this.userPreferences.get(PERSISTENCE_KEY);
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
    public List<MiniGitException> getErrorsLoadingPreferences() {
        return Collections.unmodifiableList(this.loadErrorsList);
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

        if (languageChanged) {
            this.setLanguage(language);
        }
        if (persistenceChanged) {
            this.setPersistence(persistence);
        }

        return languageChanged || persistenceChanged;
    }

    private Map<String, String> loadStoredPreferences() {
        try {
            return this.preferencesDao.getPreferences();
        } catch (PreferencesException e) {
            this.loadErrorsList.add(e);
            return null;
        }
    }

    private boolean isCorrupted(Map<String, String> storedPreferences) {
        return storedPreferences == null
                || !this.getLanguage().equals(storedPreferences.get(LANGUAGE_KEY))
                || !this.getPersistence().equals(storedPreferences.get(PERSISTENCE_KEY));
    }

    private void repairStoredPreferences() {
        try {
            this.preferencesDao.savePreferences(this.userPreferences);
        } catch (PreferencesException e) {
            this.loadErrorsList.add(e);
        }
    }

    private String validOrDefault(Map<String, String> preferences, String key, List<String> supportedValues,
                                  String unsupportedValueMessageKey) {
        String value = preferences == null ? null : preferences.get(key);

        if (value == null) {
            return this.defaultPreferences.get(key);
        }

        if (supportedValues.contains(value.trim())) {
            return value.trim();
        }

        this.loadErrorsList.add(new PreferencesException(
                unsupportedValueMessageKey, value, String.join(", ", supportedValues)));
        return this.defaultPreferences.get(key);
    }

    private void setPreference(String key, String value, List<String> supportedValues, String unsupportedValueMessageKey) {
        if (value == null || !supportedValues.contains(value)) {
            throw new PreferencesException(unsupportedValueMessageKey, value, String.join(", ", supportedValues));
        }

        Map<String, String> updatedPreferences = new HashMap<>(this.userPreferences);
        updatedPreferences.put(key, value);

        this.preferencesDao.savePreferences(updatedPreferences);
        this.userPreferences = updatedPreferences;
    }
}
