package ch.supsi.minigit.backend.dataaccess.properties;

import ch.supsi.minigit.backend.business.exceptions.TranslationsException;
import ch.supsi.minigit.backend.business.interfaces.TranslationsDataAccessInterface;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.ResourceBundle;

public class TranslationsPropertiesDataAccess implements TranslationsDataAccessInterface {

    // i18n/messages_<language>.properties, read as UTF-8 (default for properties bundles since Java 9)
    private static final String TRANSLATIONS_BUNDLE = "i18n.messages";

    private static TranslationsPropertiesDataAccess myself;

    protected TranslationsPropertiesDataAccess() {}

    public static TranslationsPropertiesDataAccess getInstance() {
        if (myself == null) {
            myself = new TranslationsPropertiesDataAccess();
        }

        return myself;
    }

    @Override
    public ResourceBundle getTranslations(Locale locale) {
        Objects.requireNonNull(locale, "locale must not be null");

        try {
            // no fallback to the JVM default locale: a missing language must not be silently replaced by another one
            return ResourceBundle.getBundle(
                    TRANSLATIONS_BUNDLE,
                    locale,
                    ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES)
            );
        } catch (MissingResourceException e) {
            throw new TranslationsException("Missing translations for the language " + locale.toLanguageTag(), e);
        }
    }
}
