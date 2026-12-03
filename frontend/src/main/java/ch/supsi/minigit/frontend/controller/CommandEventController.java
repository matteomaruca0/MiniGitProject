package ch.supsi.minigit.frontend.controller;

import java.util.List;

public interface CommandEventController extends EventController {
    // a command line of the GUI command line
    void executeCommand(String command);

    // a command line of the CLI, which also offers the commands for the CLI only (none at the moment)
    void executeCliCommand(String command);

    // add all the relevant missing behaviours
    // ...

}
