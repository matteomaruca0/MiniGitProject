package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;

import java.util.ResourceBundle;

public interface TranslationsBusinessInterface {

    /**
     * Returns the message of the given key in the language of the preferences.
     * Messages with arguments are {@link java.text.MessageFormat} patterns (e.g. {@code File ''{0}'' not found}),
     * messages without arguments are returned as they are.
     * If the key is missing, the key itself is returned.
     */
    String translate(String key, Object... arguments);

    /**
     * Returns the message of the exception key, filled with the exception arguments.
     */
    String translate(MiniGitException exception);

    /**
     * Returns the translations of the language of the preferences, e.g. for the FXML {@code %key} texts.
     */
    ResourceBundle getResourceBundle();
}
