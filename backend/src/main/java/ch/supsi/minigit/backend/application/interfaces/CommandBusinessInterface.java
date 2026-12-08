package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface CommandBusinessInterface {

    // CommandLine
    List<String> execute(String commandLine);
}
