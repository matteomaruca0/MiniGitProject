package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;

import java.util.List;

public interface CommandControllerInterface {

    CommandResult executeCommand(String commandLine, Client client);

    // the output of the help command, the same in both clients
    List<String> getHelp();
}
