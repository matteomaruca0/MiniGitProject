package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

import java.util.ResourceBundle;

public interface TranslationsControllerInterface {

    String translate(String key, Object... arguments);

    String translate(MiniGitException exception);

    ResourceBundle getResourceBundle();
}
