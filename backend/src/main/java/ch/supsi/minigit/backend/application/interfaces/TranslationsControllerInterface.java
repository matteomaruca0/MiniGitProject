package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.TranslationsDTO;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

public interface TranslationsControllerInterface {

    String translate(String key, Object... arguments);

    String translate(MiniGitException exception);

    TranslationsDTO getTranslations();
}
