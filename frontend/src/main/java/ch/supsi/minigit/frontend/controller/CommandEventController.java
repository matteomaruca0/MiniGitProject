package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public interface CommandEventController extends EventController {

    // the views updated after every command
    void initialize(List<DataView> views);

    // a command line of the GUI command line
    void executeCommand(String command);

    // a command line of the CLI, which also offers the commands for the CLI only (ls, preferences)
    void executeCliCommand(String command);

    // the help of the GUI menu, the same as the help command
    void showHelp();

    // add all the relevant missing behaviours
    // ...

}
