package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.PreferencesDTO;

public interface PreferencesControllerInterface {

    PreferencesDTO getPreferences();

    FeedbackDTO savePreferences(String language, String persistence);

    FeedbackDTO getErrorsLoadingPreferences();
}
