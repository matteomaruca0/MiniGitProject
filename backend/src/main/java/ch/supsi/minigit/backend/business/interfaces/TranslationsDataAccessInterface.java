package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.exceptions.TranslationsException;

import java.util.Locale;
import java.util.ResourceBundle;

public interface TranslationsDataAccessInterface {

    /**
     * Returns the translations of the given language.
     *
     * @throws TranslationsException if there are no translations for the language
     */
    ResourceBundle getTranslations(Locale locale);
}
