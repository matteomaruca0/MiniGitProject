package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.TranslationsDTO;
import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsControllerInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import com.google.inject.Inject;

import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class TranslationsController implements TranslationsControllerInterface {

    private final TranslationsBusinessInterface translationsModel;

    private final PreferencesBusinessInterface preferencesModel;

    @Inject
    protected TranslationsController(TranslationsBusinessInterface translationsModel,
                                     PreferencesBusinessInterface preferencesModel) {
        this.translationsModel = translationsModel;
        this.preferencesModel = preferencesModel;
    }

    @Override
    public String translate(String key, Object... arguments) {
        return this.translationsModel.translate(key, arguments);
    }

    @Override
    public String translate(MiniGitException exception) {
        return this.translationsModel.translate(exception);
    }

    // the ResourceBundle stays in the backend: the frontend gets only its texts, as a map
    @Override
    public TranslationsDTO getTranslations() {
        ResourceBundle bundle = this.translationsModel.getResourceBundle();
        Map<String, String> messages = new HashMap<>();
        for (String key : bundle.keySet()) {
            messages.put(key, bundle.getString(key));
        }
        return new TranslationsDTO(this.preferencesModel.getLanguage(), messages);
    }
}
