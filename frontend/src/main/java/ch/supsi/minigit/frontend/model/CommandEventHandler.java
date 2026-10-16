package ch.supsi.minigit.frontend.model;

import java.util.List;

public interface CommandEventHandler extends EventHandler {

    // a command line of the GUI command line
    void executeCommand(String command);

    // a command line of the CLI, which also offers the commands for the CLI only (ls)
    void executeCliCommand(String command);

    String getCurrentCommand();

    // the output of the current command, already translated: none after a successful command
    List<String> getCurrentCommandOutput();

    // true if the current command cleared the output area (clear)
    boolean hasClearedOutput();

    // true if the current command asks the user the new preferences (p)
    boolean hasRequestedPreferences();

}
