package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;

public interface CommandControllerInterface {

    CommandResult executeCommand(String commandLine, Client client);
}
