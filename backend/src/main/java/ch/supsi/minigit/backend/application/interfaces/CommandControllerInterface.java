package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface CommandControllerInterface {

    // CommandLine
    List<String> executeCommand(String commandLine);
}
