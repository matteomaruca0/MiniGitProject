package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;

import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

// the only API of the backend used by the frontend: its types are Java types or interfaces of this package,
// never the classes of the business layer
public interface MiniGitControllerFacadeInterface {

    // PREFERENCES

    String getLanguage();

    String getPersistence();

    List<String> getSupportedLanguages();

    List<String> getSupportedPersistences();

    /**
     * Saves the given preferences, applied at the next start (cold reload): only the changed ones are written.
     *
     * @return the translated feedback for the user: the preferences have been saved, they have not changed,
     * or the message of the error (e.g. an unsupported value or a preferences file that cannot be written)
     */
    String savePreferences(String language, String persistence);

    // TRANSLATIONS

    String translate(String key, Object... arguments);

    ResourceBundle getResourceBundle();

    // REPO

    /**
     * Creates a new empty repository, not saved.
     *
     * @return the translated feedback for the user: the repository has been created,
     * or the message of the error (a repository is already open)
     */
    String newRepository(String nameRepo);

    /**
     * Saves the open repository with the persistence of the preferences.
     *
     * @return the translated feedback for the user: the repository has been saved,
     * or the message of the error (no repository open, or the persistence cannot save it)
     */
    String saveRepository();

    boolean isOpenRepo();

    // COMMANDS

    /**
     * Executes a command line of the GUI command line, which does not offer the commands for the CLI only (ls, preferences).
     *
     * @return the translated output for the user: none after a successful command,
     * {@code <command>: command not found} for an unknown command, {@code usage: <command synopsis>} for a wrong syntax,
     * the translated message of the error otherwise
     */
    CommandResultInterface executeGuiCommand(String commandLine);

    /**
     * Executes a command line of the CLI, which offers all the commands.
     *
     * @return the translated output for the user, as for {@link #executeGuiCommand(String)}
     */
    CommandResultInterface executeCliCommand(String commandLine);

    /**
     * The help of the GUI menu: the same lines as the help command in the GUI command line and in the CLI.
     *
     * @return every command, one per line: its synopsis and its translated description
     */
    List<String> getHelp();

    // REPOSITORY

    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();
}
