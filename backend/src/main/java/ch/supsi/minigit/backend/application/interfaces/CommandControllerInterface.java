package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface CommandControllerInterface {

    // a command line of the GUI command line, which does not offer the commands for the CLI only
    List<String> executeCommand(String commandLine);

    // a command line of the CLI, which offers all the commands
    List<String> executeCliCommand(String commandLine);
}
