package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.CommandResultInterface;

import java.util.List;

/**
 * What the user sees after a command line, in the GUI output area or in the CLI.
 *
 * @param clearsOutput      true if the output area must be cleared before showing the output (e.g. {@code clear})
 * @param opensPreferences  true if the client must ask the user the new preferences (e.g. {@code preferences})
 * @param output            the lines to show, already translated; none after a successful command, unless it shows
 *                          something (e.g. {@code help})
 */
public record CommandResult(boolean clearsOutput, boolean opensPreferences, List<String> output) implements CommandResultInterface {

    public CommandResult {
        output = List.copyOf(output);
    }

    // no feedback, e.g. after a successful command
    public static CommandResult none() {
        return new CommandResult(false, false, List.of());
    }

    public static CommandResult of(List<String> output) {
        return new CommandResult(false, false, output);
    }

    public static CommandResult of(String line) {
        return of(List.of(line));
    }

    public static CommandResult clearOutput() {
        return new CommandResult(true, false, List.of());
    }

    public static CommandResult openPreferences() {
        return new CommandResult(false, true, List.of());
    }
}
