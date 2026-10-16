package ch.supsi.minigit.backend.application;

import java.util.List;

/**
 * What the user sees after a command line, in the GUI output area or in the CLI.
 */
public interface CommandResultInterface {

    // true if the output area must be cleared before showing the output (e.g. clear)
    boolean clearsOutput();

    // the lines to show, already translated: none after a successful command, unless it shows something (e.g. help)
    List<String> output();
}
