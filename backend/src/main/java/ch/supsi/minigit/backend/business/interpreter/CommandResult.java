package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.CommandResultInterface;

import java.util.List;

/**
 * What the user sees after a command line, in the GUI output area or in the CLI.
 *
 * @param clearsOutput true if the output area must be cleared before showing the output (e.g. {@code clear})
 * @param output       the lines to show, already translated; none after a successful command, unless it shows something
 *                     (e.g. {@code help})
 */
public record CommandResult(boolean clearsOutput, List<String> output) implements CommandResultInterface {

    public CommandResult {
        output = List.copyOf(output);
    }

    // no feedback, e.g. after a successful command
    public static CommandResult none() {
        return new CommandResult(false, List.of());
    }

    public static CommandResult of(List<String> output) {
        return new CommandResult(false, output);
    }

    public static CommandResult of(String line) {
        return of(List.of(line));
    }

    public static CommandResult clearOutput() {
        return new CommandResult(true, List.of());
    }
}
