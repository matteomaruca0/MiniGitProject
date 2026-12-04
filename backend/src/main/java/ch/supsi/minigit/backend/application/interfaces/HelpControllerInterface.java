package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface HelpControllerInterface {

    // every command with its synopsis and its translated description, the same in both clients
    List<String> getHelp();
}
