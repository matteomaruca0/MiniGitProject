package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.interfaces.TranslationsDataAccessInterface;
import com.google.inject.Inject;

import java.text.MessageFormat;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;

public class TranslationsModel implements TranslationsBusinessInterface {

    private final Locale locale;
    private final ResourceBundle translations;

    @Inject
    protected TranslationsModel(TranslationsDataAccessInterface translationsDao, PreferencesBusinessInterface preferencesModel) {
        this(translationsDao, preferencesModel.getLanguage());
    }

    protected TranslationsModel(TranslationsDataAccessInterface translationsDao, String language) {
        this.locale = Locale.forLanguageTag(language);
        this.translations = translationsDao.getTranslations(this.locale);
    }

    @Override
    public String translate(String key, Object... arguments) {
        if (!this.translations.containsKey(key)) {
            return key;
        }

        String message = this.translations.getString(key);

        if (arguments == null || arguments.length == 0) {
            return message;
        }

        Object[] messageArguments = Arrays.stream(arguments)
                .map(argument -> argument instanceof Instant instant ? Date.from(instant) : argument)
                .toArray();

        return new MessageFormat(message, this.locale).format(messageArguments);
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
