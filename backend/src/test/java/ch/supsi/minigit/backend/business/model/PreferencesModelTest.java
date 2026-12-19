package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.interfaces.PreferencesDataAccessInterface;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PreferencesModelTest {

    private static class PreferencesDataAccessFake implements PreferencesDataAccessInterface {

        private final Map<String, String> storedPreferences;
        private boolean readSucceeds = true;
        private boolean saveSucceeds = true;

        private Map<String, String> savedPreferences;
        private int saveCount;

        PreferencesDataAccessFake(Map<String, String> storedPreferences) {
            this.storedPreferences = storedPreferences;
        }

        @Override
        public Map<String, String> getPreferences() {
            if (!this.readSucceeds) {
                throw new PreferencesException("preferences.error.fileRead", "preferences.properties");
            }
            return this.storedPreferences;
        }

        @Override
        public Map<String, String> getDefaultPreferences() {
            return preferences("en-US", "filesystem");
        }

        @Override
        public List<String> getSupportedLanguages() {
            return List.of("en-US", "it-CH");
        }

        @Override
        public List<String> getSupportedPersistences() {
            return List.of("filesystem", "database");
        }

        @Override
        public void savePreferences(Map<String, String> preferences) {
            this.saveCount++;
            if (!this.saveSucceeds) {
                throw new PreferencesException("preferences.error.fileWrite", "preferences.properties");
            }
            this.savedPreferences = preferences;
        }
    }

    private static Map<String, String> preferences(String language, String persistence) {
        Map<String, String> preferences = new HashMap<>();
        if (language != null) preferences.put(PreferencesModel.LANGUAGE_KEY, language);
        if (persistence != null) preferences.put(PreferencesModel.PERSISTENCE_KEY, persistence);
        return preferences;
    }

    @Test
    void validStoredValuesAreLoaded() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences("it-CH", "database")));

        assertEquals("it-CH", model.getLanguage());
        assertEquals("database", model.getPersistence());
    }

    @Test
    void storedValuesAreTrimmed() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences(" it-CH ", "database  ")));

        assertEquals("it-CH", model.getLanguage());
        assertEquals("database", model.getPersistence());
    }

    @Test
    void invalidStoredValuesFallBackToDefaults() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences("fr", "cloud")));

        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void missingStoredValuesFallBackToDefaults() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(Map.of()));

        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void nullStoredPreferencesFallBackToDefaults() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(null));

        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void unreadablePreferencesFileFallsBackToDefaults() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("it-CH", "database"));
        dao.readSucceeds = false;

        PreferencesModel model = assertDoesNotThrow(() -> new PreferencesModel(dao));

        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void validStoredValuesAreNotRewritten() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("it-CH", "database"));

        new PreferencesModel(dao);

        assertEquals(0, dao.saveCount);
    }

    @Test
    void onlyTheCorruptedValueIsRepairedInTheFile() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("it-CH", "abcd"));

        new PreferencesModel(dao);

        assertEquals(1, dao.saveCount);
        assertEquals(preferences("it-CH", "filesystem"), dao.savedPreferences);
    }

    @Test
    void allCorruptedValuesAreRepairedInTheFile() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("euskbsk", "ciao"));

        new PreferencesModel(dao);

        assertEquals(preferences("en-US", "filesystem"), dao.savedPreferences);
    }

    @Test
    void missingValuesAreAddedToTheFile() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("it-CH", null));

        new PreferencesModel(dao);

        assertEquals(preferences("it-CH", "filesystem"), dao.savedPreferences);
    }

    @Test
    void unreadablePreferencesFileIsRewrittenWithDefaults() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(null);
        dao.readSucceeds = false;

        new PreferencesModel(dao);

        assertEquals(preferences("en-US", "filesystem"), dao.savedPreferences);
    }

    @Test
    void failedRepairDoesNotStopTheApplication() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("it-CH", "abcd"));
        dao.saveSucceeds = false;

        PreferencesModel model = assertDoesNotThrow(() -> new PreferencesModel(dao));

        assertEquals("it-CH", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void supportedValuesAreExposed() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(Map.of()));

        assertEquals(List.of("en-US", "it-CH"), model.getSupportedLanguages());
        assertEquals(List.of("filesystem", "database"), model.getSupportedPersistences());
    }

    @Test
    void setLanguageSavesAllPreferences() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("en-US", "database"));
        PreferencesModel model = new PreferencesModel(dao);

        assertDoesNotThrow(() -> model.setLanguage("it-CH"));

        assertEquals(preferences("it-CH", "database"), dao.savedPreferences);
        assertEquals("it-CH", model.getLanguage());
    }

    @Test
    void setPersistenceSavesAllPreferences() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("it-CH", "filesystem"));
        PreferencesModel model = new PreferencesModel(dao);

        assertDoesNotThrow(() -> model.setPersistence("database"));

        assertEquals(preferences("it-CH", "database"), dao.savedPreferences);
        assertEquals("database", model.getPersistence());
    }

    @Test
    void unsupportedValuesAreRejectedAndNotSaved() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("en-US", "filesystem"));
        PreferencesModel model = new PreferencesModel(dao);

        assertThrows(PreferencesException.class, () -> model.setLanguage("fr"));
        assertThrows(PreferencesException.class, () -> model.setLanguage(null));
        assertThrows(PreferencesException.class, () -> model.setPersistence("cloud"));
        assertThrows(PreferencesException.class, () -> model.setPersistence(null));

        assertEquals(0, dao.saveCount);
        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void unsupportedValuesCarryTheMessageKeyAndArguments() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences("en-US", "filesystem")));

        PreferencesException language = assertThrows(PreferencesException.class, () -> model.setLanguage("fr"));
        PreferencesException persistence = assertThrows(PreferencesException.class, () -> model.setPersistence("cloud"));

        assertEquals("preferences.error.unsupportedLanguage", language.getMessageKey());
        assertArrayEquals(new Object[]{"fr", "en-US, it-CH"}, language.getMessageArguments());
        assertEquals("preferences.error.unsupportedPersistence", persistence.getMessageKey());
        assertArrayEquals(new Object[]{"cloud", "filesystem, database"}, persistence.getMessageArguments());
    }

    @Test
    void failedSaveKeepsCurrentValues() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("en-US", "filesystem"));
        dao.saveSucceeds = false;
        PreferencesModel model = new PreferencesModel(dao);

        assertThrows(PreferencesException.class, () -> model.setLanguage("it-CH"));
        assertThrows(PreferencesException.class, () -> model.setPersistence("database"));

        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void changedPreferencesAreSaved() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("en-US", "filesystem"));
        PreferencesModel model = new PreferencesModel(dao);

        assertTrue(model.savePreferences("it-CH", "database"));

        assertEquals(preferences("it-CH", "database"), dao.savedPreferences);
        assertEquals("it-CH", model.getLanguage());
        assertEquals("database", model.getPersistence());
    }

    @Test
    void onlyTheChangedPreferenceIsSaved() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("en-US", "filesystem"));
        PreferencesModel model = new PreferencesModel(dao);

        assertTrue(model.savePreferences("en-US", "database"));

        assertEquals(1, dao.saveCount);
        assertEquals(preferences("en-US", "database"), dao.savedPreferences);
    }

    @Test
    void unchangedPreferencesAreNotSaved() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("en-US", "filesystem"));
        PreferencesModel model = new PreferencesModel(dao);

        assertFalse(model.savePreferences("en-US", "filesystem"));

        assertEquals(0, dao.saveCount);
    }

    @Test
    void afterAnErrorTheFollowingPreferencesAreNotSaved() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("en-US", "filesystem"));
        PreferencesModel model = new PreferencesModel(dao);

        assertThrows(PreferencesException.class, () -> model.savePreferences("fr", "database"));

        assertEquals(0, dao.saveCount);
        assertEquals("en-US", model.getLanguage());
        assertEquals("filesystem", model.getPersistence());
    }

    @Test
    void validStoredValuesProduceNoLoadingErrors() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences("it-CH", "database")));

        assertTrue(model.getErrorsLoadingPreferences().isEmpty());
    }

    @Test
    void missingStoredValuesAreNotReportedAsErrors() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences("it-CH", null)));

        assertTrue(model.getErrorsLoadingPreferences().isEmpty());
    }

    @Test
    void unsupportedStoredValuesAreReported() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences("fr", "cloud")));

        List<MiniGitException> errors = model.getErrorsLoadingPreferences();

        assertEquals(2, errors.size());
        assertEquals("preferences.error.unsupportedLanguage", errors.get(0).getMessageKey());
        assertArrayEquals(new Object[]{"fr", "en-US, it-CH"}, errors.get(0).getMessageArguments());
        assertEquals("preferences.error.unsupportedPersistence", errors.get(1).getMessageKey());
        assertArrayEquals(new Object[]{"cloud", "filesystem, database"}, errors.get(1).getMessageArguments());
    }

    @Test
    void unreadableFileIsReported() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(null);
        dao.readSucceeds = false;

        PreferencesModel model = new PreferencesModel(dao);

        assertEquals(List.of("preferences.error.fileRead"), messageKeys(model.getErrorsLoadingPreferences()));
    }

    @Test
    void failedRepairIsReported() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(preferences("it-CH", "abcd"));
        dao.saveSucceeds = false;

        PreferencesModel model = new PreferencesModel(dao);

        assertEquals(List.of("preferences.error.unsupportedPersistence", "preferences.error.fileWrite"),
                messageKeys(model.getErrorsLoadingPreferences()));
    }

    @Test
    void missingFileThatCannotBeCreatedIsReportedOnce() {
        PreferencesDataAccessFake dao = new PreferencesDataAccessFake(Map.of());
        dao.saveSucceeds = false;

        PreferencesModel model = new PreferencesModel(dao);

        assertEquals(1, dao.saveCount);
        assertEquals(List.of("preferences.error.fileWrite"), messageKeys(model.getErrorsLoadingPreferences()));
    }

    @Test
    void loadingErrorsCannotBeModifiedFromOutside() {
        PreferencesModel model = new PreferencesModel(new PreferencesDataAccessFake(preferences("fr", "database")));

        assertThrows(UnsupportedOperationException.class, () -> model.getErrorsLoadingPreferences().clear());
    }

    private static List<String> messageKeys(List<MiniGitException> errors) {
        return errors.stream().map(MiniGitException::getMessageKey).toList();
    }
}
