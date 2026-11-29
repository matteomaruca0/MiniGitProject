package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface HelpControllerInterface {

    // every command with its synopsis and its translated description, the same in both clients
    List<String> getHelp();

    // the commands for the CLI only, printed when the CLI starts
    List<String> getCliMenu();

    // the commands that work on the open repository, printed by the CLI once one is open
    List<String> getRepositoryHelp();
}
