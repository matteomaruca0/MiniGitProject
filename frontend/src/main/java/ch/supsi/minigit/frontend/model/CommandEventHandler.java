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

    // the action asked by the current command (clear, preferences, help, about, quit), empty for the other commands
    Optional<CommandAction> getRequestedAction();

    // every command with its synopsis and its translated description, the same in both clients
    List<String> getHelp();

    // the menu printed when the CLI starts: the commands for the CLI only, with their translated description
    List<String> getCliMenu();

    // the commands on the open repository, with their translated description: the CLI prints them once one is open
    List<String> getRepositoryHelp();

}
