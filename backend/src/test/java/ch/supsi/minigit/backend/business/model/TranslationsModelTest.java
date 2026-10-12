package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.exceptions.TranslationsException;
import ch.supsi.minigit.backend.business.interfaces.TranslationsDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;

class TranslationsModelTest {

    // in-memory data access: the model is tested without the real bundles
    private static class TranslationsDataAccessFake implements TranslationsDataAccessInterface {

        private final Map<String, String> translationsByLanguage = Map.of(
                "en", """
                        action.quit=Quit
                        file.error.notFound=File ''{0}'' not found in branch {1}
                        file.count={0,number,integer} files
                        """,
                "it", """
                        action.quit=Esci
                        file.error.notFound=File ''{0}'' non trovato nel branch {1}
                        file.count={0,number,integer} file
                        userFeedback.placeholder=Questa è l'area dei messaggi
                        """
        );

        @Override
        public ResourceBundle getTranslations(Locale locale) {
            String translations = this.translationsByLanguage.get(locale.getLanguage());
            if (translations == null) {
                throw new TranslationsException("Missing translations for the language " + locale.toLanguageTag(), null);
            }

            try {
                return new PropertyResourceBundle(new StringReader(translations));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    private static TranslationsModel model(String language) {
        return new TranslationsModel(new TranslationsDataAccessFake(), language);
    }

    @Test
    void switchingLanguageSwitchesTheMessages() {
        assertEquals("Quit", model("en-US").translate("action.quit"));
        assertEquals("Esci", model("it-CH").translate("action.quit"));
    }

    @Test
    void argumentsAreInsertedInTheMessage() {
        assertEquals("File 'a.txt' not found in branch main", model("en-US").translate("file.error.notFound", "a.txt", "main"));
        assertEquals("File 'a.txt' non trovato nel branch main", model("it-CH").translate("file.error.notFound", "a.txt", "main"));
    }

    @Test
    void numbersAreFormattedWithTheLanguage() {
        String swissItalianNumber = NumberFormat.getIntegerInstance(Locale.forLanguageTag("it-CH")).format(1234);

        assertEquals("1,234 files", model("en-US").translate("file.count", 1234));
        assertEquals(swissItalianNumber + " file", model("it-CH").translate("file.count", 1234));
    }

    @Test
    void messagesWithoutArgumentsAreReturnedAsTheyAre() {
        // like FXML %key: the apostrophes must not be interpreted as MessageFormat quotes
        assertEquals("Questa è l'area dei messaggi", model("it-CH").translate("userFeedback.placeholder"));
        assertEquals("Questa è l'area dei messaggi", model("it-CH").translate("userFeedback.placeholder", (Object[]) null));
    }

    @Test
    void missingKeyReturnsTheKey() {
        assertEquals("missing.key", model("en-US").translate("missing.key"));
        assertEquals("missing.key", model("en-US").translate("missing.key", "a.txt"));
    }

    @Test
    void domainExceptionsAreTranslatedWithTheirArguments() {
        PreferencesException exception = new PreferencesException("file.error.notFound", "a.txt", "main");

        assertEquals("File 'a.txt' not found in branch main", model("en-US").translate(exception));
        assertEquals("File 'a.txt' non trovato nel branch main", model("it-CH").translate(exception));
    }

    @Test
    void resourceBundleIsTheOneOfTheLanguage() {
        assertEquals("Esci", model("it-CH").getResourceBundle().getString("action.quit"));
    }

    @Test
    void missingTranslationsStopTheModelCreation() {
        assertThrows(TranslationsException.class, () -> model("fr-FR"));
    }

    @Test
    void realPreferencesExceptionsAreTranslated() {
        // the keys thrown by the preferences must exist in the real bundles
        PreferencesException exception = new PreferencesException("preferences.error.unsupportedLanguage", "fr", "en-US, it-CH");

        TranslationsModel english = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), "en-US");
        TranslationsModel italian = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), "it-CH");

        assertEquals("Unsupported language 'fr'. Supported languages: en-US, it-CH", english.translate(exception));
        assertEquals("Lingua 'fr' non supportata. Lingue supportate: en-US, it-CH", italian.translate(exception));
    }
}
