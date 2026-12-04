package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface CommandBusinessInterface {

    // a command line of the GUI command line, which does not offer the commands for the CLI only (the menu of the CLI)
    List<String> execute(String commandLine);

    // a command line of the CLI, which offers all the commands
    List<String> executeCli(String commandLine);
}
