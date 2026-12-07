package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.PreferencesDTO;

public interface PreferencesControllerInterface {

    // the preferences of the user and the supported values, in one DTO
    PreferencesDTO getPreferences();

    // saves the changed preferences and returns the translated feedback for the user, also in case of errors
    FeedbackDTO savePreferences(String language, String persistence);
}
