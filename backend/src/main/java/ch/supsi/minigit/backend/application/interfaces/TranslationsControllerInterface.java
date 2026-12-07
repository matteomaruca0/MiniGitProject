package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.TranslationsDTO;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

public interface TranslationsControllerInterface {

    String translate(String key, Object... arguments);

    String translate(MiniGitException exception);

    // the language of the preferences with all its texts (key -> translated text), as data for the frontend
    TranslationsDTO getTranslations();
}
