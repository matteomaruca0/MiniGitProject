package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsControllerInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import com.google.inject.Inject;

import java.util.ResourceBundle;

public class TranslationsController implements TranslationsControllerInterface {

    private final TranslationsBusinessInterface translationsModel;

    @Inject
    protected TranslationsController(TranslationsBusinessInterface translationsModel) {
        this.translationsModel = translationsModel;
    }

    @Override
    public String translate(String key, Object... arguments) {
        return this.translationsModel.translate(key, arguments);
    }

    @Override
    public String translate(MiniGitException exception) {
        return this.translationsModel.translate(exception);
    }

    @Override
    public ResourceBundle getResourceBundle() {
        return this.translationsModel.getResourceBundle();
    }
}
