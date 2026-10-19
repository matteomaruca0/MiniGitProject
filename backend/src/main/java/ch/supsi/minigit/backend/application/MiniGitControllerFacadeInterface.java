package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.dto.FileItemDTO;

import java.util.List;
import java.util.ResourceBundle;

public interface MiniGitControllerFacadeInterface {

    // PREFERENCES

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    /**
     * Saves the given language, applied at the next start.
     *
     * @throws PreferencesException if the language is not supported or cannot be saved
     */
    void setLanguage(String language);

    /**
     * Saves the given persistence layer, applied at the next start.
     *
     * @throws PreferencesException if the persistence is not supported or cannot be saved
     */
    void setPersistence(String persistence);

    // TRANSLATIONS

    String translate(String key, Object... arguments);

    String translate(MiniGitException exception);

    ResourceBundle getResourceBundle();

    // COMMANDS

    /**
     * Executes a command line of the GUI command line or of the CLI.
     *
     * @return the translated output for the user: none after a successful command,
     * {@code <command>: command not found} for an unknown command, {@code usage: <command synopsis>} for a wrong syntax,
     * the translated message of the error otherwise
     */
    CommandResult executeCommand(String commandLine, Client client);

    // FILES

    void addFiles(String... names);

    void removeFiles(String... names);

    List<FileItemDTO> listFiles(String... names);

    String readContent(String name);
}
