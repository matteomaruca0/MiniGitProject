package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;

import java.util.List;
import java.util.Map;

public interface PreferencesDataAccessInterface {

    Map<String, String> getPreferences();

    Map<String, String> getDefaultPreferences();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    void savePreferences(Map<String, String> preferences);
}
