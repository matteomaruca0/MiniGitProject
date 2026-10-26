package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.interfaces.TranslationsDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class TranslationsModel implements TranslationsBusinessInterface {

    private static TranslationsModel myself;

    private final Locale locale;
    private final ResourceBundle translations;

    protected TranslationsModel(TranslationsDataAccessInterface translationsDao, String language) {
        this.locale = Locale.forLanguageTag(language);
        this.translations = translationsDao.getTranslations(this.locale);
    }

    public static TranslationsModel getInstance() {
        if (myself == null) {
            // the language is read only at startup: a change of the preferences is applied at the next start (cold reload)
            myself = new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), PreferencesModel.getInstance().getLanguage());
        }

        return myself;
    }

    @Override
    public String translate(String key, Object... arguments) {
        if (!this.translations.containsKey(key)) {
            // a missing translation must not stop the application: the key is shown instead
            return key;
        }

        String message = this.translations.getString(key);

        // messages without arguments are used as they are, like FXML does with %key
        if (arguments == null || arguments.length == 0) {
            return message;
        }

        return new MessageFormat(message, this.locale).format(arguments);
    }

    @Override
    public String translate(MiniGitException exception) {
        return this.translate(exception.getMessageKey(), exception.getMessageArguments());
    }

    @Override
    public ResourceBundle getResourceBundle() {
        return this.translations;
    }
}
