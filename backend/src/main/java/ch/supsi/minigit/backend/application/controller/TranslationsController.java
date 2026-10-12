package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsControllerInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.model.TranslationsModel;

import java.util.ResourceBundle;

public class TranslationsController implements TranslationsControllerInterface {

    private static TranslationsController myself;

    private final TranslationsBusinessInterface translationsModel;

    protected TranslationsController() {
        this.translationsModel = TranslationsModel.getInstance();
    }

    public static TranslationsController getInstance() {
        if (myself == null) {
            myself = new TranslationsController();
        }

        return myself;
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
