package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.business.model.PreferencesModel;

import java.util.List;

public class PreferencesController {

    private static PreferencesController myself;

    private final PreferencesBusinessInterface preferencesModel;

    protected PreferencesController() {
        this.preferencesModel = PreferencesModel.getInstance();
    }

    public static PreferencesController getInstance() {
        if (myself == null) {
            myself = new PreferencesController();
        }

        return myself;
    }

    public String getLanguage() {
        return this.preferencesModel.getLanguage();
    }

    public String getPersistence() {
        return this.preferencesModel.getPersistence();
    }

    public List<String> getSupportedLanguages() {
        return this.preferencesModel.getSupportedLanguages();
    }

    public List<String> getSupportedPersistences() {
        return this.preferencesModel.getSupportedPersistences();
    }

    public void setLanguage(String language) {
        this.preferencesModel.setLanguage(language);
    }

    public void setPersistence(String persistence) {
        this.preferencesModel.setPersistence(persistence);
    }
}
