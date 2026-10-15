package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;

public interface CommandBusinessInterface {

    /**
     * Executes a command line of the GUI command line or of the CLI.
     * The errors are not thrown but returned as translated output, following the feedback rules of the requirements:
     * no output after a successful command, {@code <command>: command not found} for an unknown command,
     * {@code usage: <command synopsis>} for a wrong syntax.
     */
    CommandResult execute(String commandLine, Client client);
}
