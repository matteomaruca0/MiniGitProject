package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.*;

import java.util.List;
import java.util.Optional;

// the only API of the backend used by the frontend: its types are Java types or interfaces of this package,
// never the classes of the business layer
public interface MiniGitControllerFacadeInterface {

    // PREFERENCES

    // the preferences of the user (language and persistence) and the values the user can choose from
    PreferencesDTO getPreferences();

    /**
     * Saves the given preferences, applied at the next start (cold reload): only the changed ones are written.
     *
     * @return the translated feedback for the user: the preferences have been saved, they have not changed,
     * or the message of the error (e.g. an unsupported value or a preferences file that cannot be written)
     */
    FeedbackDTO savePreferences(String language, String persistence);

    // TRANSLATIONS

    String translate(String key, Object... arguments);

    // every translated text of the language in the preferences, e.g. for the %key texts of the FXML of the GUI
    TranslationsDTO getTranslations();

    // REPO

    /**
     * Creates a new empty repository, not saved.
     *
     * @return the translated feedback for the user: the repository has been created,
     * or the message of the error (a repository is already open)
     */
    FeedbackDTO newRepository();

    /**
     * Saves the open repository with the persistence of the preferences.
     *
     * @return the translated feedback for the user: the repository has been saved,
     * or the message of the error (no repository open, or the persistence cannot save it)
     */
    FeedbackDTO saveRepository();

    /**
     * Saves the open repository at the given location (the path of the file or the name in the database).
     *
     * @param overwrite true if the user has confirmed to replace the repository already saved there
     * @return the translated feedback for the user: the repository has been saved,
     * or the message of the error (e.g. a repository already saved there, if overwrite is false)
     */
    FeedbackDTO saveRepositoryAs(String repositoryInfo, boolean overwrite);

    boolean isOpenRepo();

    /**
     * Opens a saved repository, replacing the open one.
     *
     * @return the translated feedback for the user: the repository has been opened, or the message of the error
     */
    FeedbackDTO loadRepository(String repositoryInfo);

    // true if the open repository has been opened or saved: otherwise "save" behaves as "save as"
    boolean isRepositorySaved();

    // true if a repository is already saved at the location: "save as" asks the user to overwrite it
    boolean repositoryExists(String repositoryInfo);

    // the names of the saved repositories for the chooser (Q&A 8), none with the file system (the GUI chooses a file)
    List<String> listSavedRepositories();

    // COMMANDS

    /**
     * @return the translated output for the user: none after a successful command,
     * {@code <command>: command not found} for an unknown command, {@code usage: <command synopsis>} for a wrong syntax,
     * the translated message of the error otherwise; the keyword of the action for the commands done by the client
     * (e.g. {@code get.help})
     */
    FeedbackDTO executeCommand(String commandLine);

    // HELP
    // every command with its synopsis and its translated description, the same in both clients
    List<String> getHelp();

    // REPOSITORY
    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();

    /**
     * The files shown by the file manager of the GUI, refreshed after every change.
     *
     * @return the names of the files of the current branch, in alphabetical order: none if no repository is open
     */
    List<String> getCurrentBranchFileNames();

    /**
     * Whether quitting loses some work: the clients ask the user before quitting (user story 4).
     *
     * @return true if the open repository has changes that are not saved yet (e.g. a new repository, or a new file),
     * false if it is saved or no repository is open
     */
    boolean hasUnsavedChanges();

    // BRANCHES

    FeedbackDTO checkoutNewBranch(String branchName);

    List<String> listBranches();

    // FILES

    /**
     * Creates new empty files in the current branch, e.g. with the new file dialog of the GUI (user story 9):
     * the repository then has unsaved changes.
     *
     * @return the translated feedback for the user: the files have been created,
     * or the message of the error (no repository open, an invalid name, or a file with the same name)
     */
    FeedbackDTO addFiles(String... names);

    /**
     * Removes files from the current branch, e.g. with "Delete file" of the GUI (user story 12):
     * the repository then has unsaved changes.
     *
     * @return the translated feedback for the user: the files have been deleted,
     * or the message of the error (no repository open, or a file that is not in the current branch)
     */
    FeedbackDTO removeFiles(String... names);

    Optional<String> readContent(String name);

    /**
     * The pending edits of a file typed in the text editor of the GUI: the file is unsaved (e.g. {@code ls -l} marks it
     * with an asterisk like the file manager) until it is saved or reset; the repository state does not change.
     */
    void changeFileContent(FileContentDTO fileContentDTO);

    /**
     * Saves the content of a file edited in the text editor of the GUI into the repository state:
     * it becomes its last saved content, and the repository then has unsaved changes.
     *
     * @return the translated feedback for the user: the file has been saved,
     * or the message of the error (no repository open, or a file that is not in the current branch)
     */
    FeedbackDTO saveFile(FileContentDTO fileContentDTO);

    /**
     * Discards the pending edits of a file: it goes back to its last saved content, NOT to the last committed one
     * (Q&A: the reset file operation).
     *
     * @return the translated feedback for the user: the file has been reset,
     * or the message of the error (no repository open, or a file that is not in the current branch)
     */
    FeedbackDTO resetFile(String name);

    // VERSION INFO

    AboutInfoDTO getAboutInfo();

    FeedbackDTO checkoutBranch(String branchName);
}
