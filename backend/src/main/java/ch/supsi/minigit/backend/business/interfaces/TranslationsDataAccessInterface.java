package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.exceptions.TranslationsException;

import java.util.Locale;
import java.util.ResourceBundle;

public interface TranslationsDataAccessInterface {

    ResourceBundle getTranslations(Locale locale);
}
