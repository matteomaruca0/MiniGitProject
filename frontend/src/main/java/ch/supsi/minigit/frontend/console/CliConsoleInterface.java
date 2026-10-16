package ch.supsi.minigit.frontend.console;

import java.util.Optional;

// the terminal of the CLI as the views see it: they read the lines typed by the user and print their output only here,
// never on System.in and System.out directly.
// All the views of the CLI share the same console (e.g. the terminal reads the command lines, the preferences view
// the answers to its questions): it reads the input in the order the user typed it.
public interface CliConsoleInterface {

    // the next line typed by the user, empty at the end of the input (Ctrl+D)
    Optional<String> readLine();

    // without a new line, e.g. for a prompt
    void print(String text);

    void println(String line);

    void println();

}
