package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.dto.PreferencesDTO;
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
    public PreferencesDTO getPreferences() {
        // il business restituisce i singoli valori, il controller li mette in un DTO per il frontend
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
            // the preferences are cold reloaded: the running application keeps using the old ones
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
}
