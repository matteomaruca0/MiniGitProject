package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;

import java.util.List;

public interface CommandControllerInterface {

    List<String> executeCommand(String commandLine);
}
