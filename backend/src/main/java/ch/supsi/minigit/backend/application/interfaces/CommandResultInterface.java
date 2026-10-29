package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

/**
 * What the user sees after a command line, in the GUI output area or in the CLI.
 */
public interface CommandResultInterface {

    // true if the output area must be cleared before showing the output (e.g. clear)
    boolean clearsOutput();

    // true if the client must ask the user the new preferences (e.g. preferences)
    boolean opensPreferences();

    // true if the client must show the help (e.g. help): the GUI in its dialog, the CLI on the terminal
    boolean opensHelp();

    // true if the client must show the application info (e.g. about): the GUI in its dialog, the CLI on the terminal
    boolean opensAbout();

    // true if the client must quit (e.g. quit), after asking the user if there are unsaved changes
    boolean quits();

    // the lines to show, already translated: none after a successful command
    List<String> output();
}
