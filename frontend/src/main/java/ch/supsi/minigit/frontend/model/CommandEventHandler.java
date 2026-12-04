package ch.supsi.minigit.frontend.model;

import java.util.List;
import java.util.Optional;

public interface CommandEventHandler extends EventHandler {

    // a command line of the GUI command line
    void executeCommand(String command);

    // a command line of the CLI, which also offers the commands for the CLI only (its menu)
    void executeCliCommand(String command);

    String getCurrentCommand();

    // the output of the current command, already translated: none after a successful command
    List<String> getCurrentCommandOutput();

    // true if the current command cleared the output area (clear)
    boolean hasClearedOutput();

    // true if the current command asks the user the new preferences (preferences)
    boolean hasRequestedPreferences();

    // true if the current command asks to show the help (help)
    boolean hasRequestedHelp();

    // true if the current command asks to show the application info (about)
    boolean hasRequestedAbout();

    // true if the current command asks to quit the application (quit)
    boolean hasRequestedQuit();

    // every command with its synopsis and its translated description, the same in both clients
    List<String> getHelp();

}
