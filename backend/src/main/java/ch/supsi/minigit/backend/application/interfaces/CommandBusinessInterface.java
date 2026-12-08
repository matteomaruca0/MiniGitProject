package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface CommandBusinessInterface {

    List<String> execute(String commandLine);
}
