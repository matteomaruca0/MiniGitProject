package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.PreferencesControllerInterface;
import ch.supsi.minigit.backend.business.model.PreferencesModel;

import java.util.List;

public class PreferencesController implements PreferencesControllerInterface {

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
    public void setLanguage(String language) {
        this.preferencesModel.setLanguage(language);
    }

    @Override
    public void setPersistence(String persistence) {
        this.preferencesModel.setPersistence(persistence);
    }
}
