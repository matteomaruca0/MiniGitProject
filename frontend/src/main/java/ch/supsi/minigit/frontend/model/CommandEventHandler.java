package ch.supsi.minigit.frontend.model;

import java.util.List;

public interface CommandEventHandler extends EventHandler {

    // a command line of the GUI command line
    void executeCommand(String command);

    String getCurrentCommand();

    // the output of the current command, already translated: none after a successful command
    List<String> getCurrentCommandOutput();

    // every command with its synopsis and its translated description, the same in both clients
    List<String> getHelp();

}
