package ch.supsi.minigit.backend.dataaccess.properties;

import ch.supsi.minigit.backend.business.exceptions.TranslationsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;

class TranslationsPropertiesDataAccessTest {

    @TempDir
    Path tempDir;

    private final TranslationsPropertiesDataAccess dao = TranslationsPropertiesDataAccess.getInstance();

    @Test
    void englishTranslationsAreLoaded() {
        ResourceBundle translations = dao.getTranslations(Locale.forLanguageTag("en-US"));

        assertEquals("Quit", translations.getString("action.quit"));
    }

    @Test
    void italianTranslationsAreLoaded() {
        ResourceBundle translations = dao.getTranslations(Locale.forLanguageTag("it-CH"));

        assertEquals("Esci", translations.getString("action.quit"));
    }

    @Test
    void translationsAreReadAsUtf8() {
        ResourceBundle translations = dao.getTranslations(Locale.forLanguageTag("it-CH"));

        assertEquals("Questa è l'area dei messaggi per l'utente...", translations.getString("userFeedback.placeholder"));
    }

    @Test
    void missingLanguageThrowsInsteadOfFallingBackToTheDefaultLocale() {
        Locale defaultLocale = Locale.getDefault();
        try {
            // a JVM in Italian must not answer with the Italian translations for an unsupported language
            Locale.setDefault(Locale.ITALIAN);

            TranslationsException exception = assertThrows(TranslationsException.class,
                    () -> dao.getTranslations(Locale.forLanguageTag("fr-FR")));

            assertNotNull(exception.getCause());
        } finally {
            Locale.setDefault(defaultLocale);
        }
    }

    @Test
    void nullLocaleIsRejected() {
        assertThrows(NullPointerException.class, () -> dao.getTranslations(null));
    }

    @Test
    void everySupportedLanguageHasAllTheKeys() {
        // the supported languages are the ones the user can choose in the preferences
        List<String> supportedLanguages = new PreferencesPropertiesDataAccess(tempDir.resolve("preferences.properties")).getSupportedLanguages();
        ResourceBundle english = dao.getTranslations(Locale.forLanguageTag("en-US"));

        assertFalse(supportedLanguages.isEmpty());
        for (String language : supportedLanguages) {
            ResourceBundle translations = assertDoesNotThrow(() -> dao.getTranslations(Locale.forLanguageTag(language)));

            assertEquals(english.keySet(), translations.keySet(), "keys of " + language + " differ from the English ones");
            for (String key : translations.keySet()) {
                assertFalse(translations.getString(key).isBlank(), "empty translation of " + key + " in " + language);
            }
        }
    }
}
