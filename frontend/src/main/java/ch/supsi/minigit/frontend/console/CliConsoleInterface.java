package ch.supsi.minigit.frontend.console;

import java.util.Optional;

public interface CliConsoleInterface {

    Optional<String> readLine();

    void print(String text);

    void println(String line);

    void println();

}
