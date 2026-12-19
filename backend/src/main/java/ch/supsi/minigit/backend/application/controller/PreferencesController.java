package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.dto.PreferencesDTO;
import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.PreferencesControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import com.google.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class PreferencesController implements PreferencesControllerInterface {

    private final PreferencesBusinessInterface preferencesModel;

    private final TranslationsBusinessInterface translationsModel;

    @Inject
    protected PreferencesController(PreferencesBusinessInterface preferencesModel, TranslationsBusinessInterface translationsModel) {
        this.preferencesModel = preferencesModel;
        this.translationsModel = translationsModel;
    }

    @Override
    public PreferencesDTO getPreferences() {
        return new PreferencesDTO(
                this.preferencesModel.getLanguage(),
                this.preferencesModel.getPersistence(),
                this.preferencesModel.getSupportedLanguages(),
                this.preferencesModel.getSupportedPersistences()
        );
    }

    @Override
    public FeedbackDTO savePreferences(String language, String persistence) {
        try {
            boolean saved = this.preferencesModel.savePreferences(language, persistence);
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate(saved ? "preferences.saved" : "preferences.unchanged")),
                    FeedbackType.INFO);
        } catch (PreferencesException e) {
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate(e)),
                    FeedbackType.ERROR);
        }
    }

    @Override
    public FeedbackDTO getErrorsLoadingPreferences() {
        List<MiniGitException> errors = this.preferencesModel.getErrorsLoadingPreferences();

        if (errors.isEmpty()) {
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate("preferences.load.correctly")),
                    FeedbackType.INFO);
        }

        List<String> messages = new ArrayList<>();
        for (MiniGitException error : errors) {
            messages.add(this.translationsModel.translate(error));
        }
        messages.add(this.translationsModel.translate("preferences.load.inUse",
                this.translationsModel.translate("preferences.language." + this.preferencesModel.getLanguage()),
                this.translationsModel.translate("preferences.persistence." + this.preferencesModel.getPersistence())));

        return new FeedbackDTO(messages, FeedbackType.ERROR);
    }
}
