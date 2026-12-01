package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.PreferencesControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import com.google.inject.Inject;

import java.util.List;

public class PreferencesController implements PreferencesControllerInterface {

    private final PreferencesBusinessInterface preferencesModel;

    private final TranslationsBusinessInterface translationsModel;

    // allows tests to use mocked models
    @Inject
    protected PreferencesController(PreferencesBusinessInterface preferencesModel, TranslationsBusinessInterface translationsModel) {
        this.preferencesModel = preferencesModel;
        this.translationsModel = translationsModel;
    }

    @Override
    public String getLanguage() {
        return this.preferencesModel.getLanguage();
    }

    @Override
    public String getPersistence() {
        return this.preferencesModel.getPersistence();
    }

    @Override
    public List<String> getSupportedLanguages() {
        return this.preferencesModel.getSupportedLanguages();
    }

    @Override
    public List<String> getSupportedPersistences() {
        return this.preferencesModel.getSupportedPersistences();
    }

    @Override
    public String savePreferences(String language, String persistence) {
        try {
            // the preferences are cold reloaded: the running application keeps using the old ones
            boolean saved = this.preferencesModel.savePreferences(language, persistence);
            return this.translationsModel.translate(saved ? "preferences.saved" : "preferences.unchanged");
        } catch (PreferencesException e) {
            return this.translationsModel.translate(e);
        }
    }
}
