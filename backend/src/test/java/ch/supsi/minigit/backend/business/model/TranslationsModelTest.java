package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exceptions.BranchAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.CommandNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.CommandSyntaxException;
import ch.supsi.minigit.backend.business.exceptions.FileAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.MergeIntoItselfException;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.NothingToCommitException;
import ch.supsi.minigit.backend.business.exceptions.PersistenceException;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.exceptions.TranslationsException;
import ch.supsi.minigit.backend.business.exceptions.UncommittedChangesException;
import ch.supsi.minigit.backend.business.interfaces.TranslationsDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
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
    void instantsAreShownWithTheDateFormatOfTheLanguageInTheTimeZoneOfTheUser() {
        Instant buildDate = LocalDateTime.of(2026, 9, 24, 13, 43).atZone(ZoneId.systemDefault()).toInstant();

        TranslationsModel english = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), "en-US");
        TranslationsModel italian = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), "it-CH");

        assertEquals("1.0 (built on 09-24-2026 at 13:43)", english.translate("about.versionWithBuildDate", "1.0", buildDate));
        assertEquals("1.0 (build del 24-09-2026 alle 13:43)", italian.translate("about.versionWithBuildDate", "1.0", buildDate));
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

    @Test
    void realCommandExceptionsAreTranslatedAsTheRequirementsSay() {
        // <command>: command not found and usage: <command synopsis>, the command and the synopsis are never translated
        TranslationsModel english = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), "en-US");
        TranslationsModel italian = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), "it-CH");

        CommandNotFoundException notFound = new CommandNotFoundException("push");
        CommandSyntaxException usage = CommandSyntaxException.usage(List.of("commit -m \"message\" FILE..."));
        CommandSyntaxException unterminatedQuote = CommandSyntaxException.unterminatedQuote();

        assertEquals("push: command not found", english.translate(notFound));
        assertEquals("push: comando non trovato", italian.translate(notFound));
        assertEquals("usage: commit -m \"message\" FILE...", english.translate(usage));
        assertEquals("uso: commit -m \"message\" FILE...", italian.translate(usage));
        assertEquals("syntax error: unclosed quotation marks", english.translate(unterminatedQuote));
        assertEquals("errore di sintassi: virgolette non chiuse", italian.translate(unterminatedQuote));
    }

    @Test
    void realDomainExceptionsAreTranslated() {
        // one instance of every domain exception: their keys must exist in the real bundles
        List<MiniGitException> exceptions = List.of(
                new NoRepositoryOpenException(),
                new FileNotFoundException("a.txt"),
                new FileAlreadyExistsException("a.txt"),
                new BranchNotFoundException("dev"),
                new BranchAlreadyExistsException("dev"),
                new MergeIntoItselfException("dev"),
                new UncommittedChangesException(List.of("a.txt", "b.txt")),
                new NothingToCommitException(),
                new InvalidNameException("a/b"),
                PersistenceException.saveFailed("demo", new IOException("disk full")),
                PersistenceException.loadFailed("demo", new IOException("disk full")),
                new CommandNotFoundException("push"),
                CommandSyntaxException.unterminatedQuote(),
                CommandSyntaxException.usage(List.of("merge BRANCH"))
        );

        for (String language : List.of("en-US", "it-CH")) {
            TranslationsModel model = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), language);

            for (MiniGitException exception : exceptions) {
                String key = exception.getMessageKey();
                String message = model.translate(exception);

                assertTrue(model.getResourceBundle().containsKey(key), "missing key " + key + " in " + language);
                // a wrong MessageFormat pattern (e.g. '{0}' instead of ''{0}'') would leave the placeholder in the message
                assertFalse(message.contains("{"), "placeholder left in " + key + " for " + language + ": " + message);
                for (Object argument : exception.getMessageArguments()) {
                    assertTrue(message.contains(argument.toString()), "argument " + argument + " missing in " + key + " for " + language + ": " + message);
                }
            }
        }
    }
}
