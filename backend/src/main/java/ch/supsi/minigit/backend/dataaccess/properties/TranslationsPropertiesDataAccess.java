package ch.supsi.minigit.backend.dataaccess.properties;

import ch.supsi.minigit.backend.business.exceptions.TranslationsException;
import ch.supsi.minigit.backend.business.interfaces.TranslationsDataAccessInterface;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.ResourceBundle;

public class TranslationsPropertiesDataAccess implements TranslationsDataAccessInterface {

    private static final String TRANSLATIONS_BUNDLE = "i18n.messages";

    protected TranslationsPropertiesDataAccess() {}

    @Override
    public ResourceBundle getTranslations(Locale locale) {
        Objects.requireNonNull(locale, "locale must not be null");

        try {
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
