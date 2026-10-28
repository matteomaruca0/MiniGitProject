package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.CommandResultInterface;

import java.util.List;

/**
 * What the user sees after a command line, in the GUI output area or in the CLI.
 * <p>
 * Some commands only ask the client to show something: each client shows it in its own way,
 * e.g. the GUI in a dialog and the CLI on the terminal.
 *
 * @param clearsOutput      true if the output area must be cleared before showing the output (e.g. {@code clear})
 * @param opensPreferences  true if the client must ask the user the new preferences (e.g. {@code preferences})
 * @param opensHelp         true if the client must show the help (e.g. {@code help})
 * @param opensAbout        true if the client must show the application info (e.g. {@code about})
 * @param quits             true if the client must quit, after asking the user if there are unsaved changes (e.g. {@code quit})
 * @param output            the lines to show, already translated; none after a successful command
 */

//FIXME è orribile avere tutti sti param, controlla se si può fare meglio
public record CommandResult(boolean clearsOutput, boolean opensPreferences, boolean opensHelp, boolean opensAbout,
                            boolean quits, List<String> output) implements CommandResultInterface {

    public CommandResult {
        output = List.copyOf(output);
    }

    // no feedback, e.g. after a successful command
    public static CommandResult none() {
        return new CommandResult(false, false, false, false, false, List.of());
    }

    public static CommandResult of(List<String> output) {
        return new CommandResult(false, false, false, false, false, output);
    }

    public static CommandResult of(String line) {
        return of(List.of(line));
    }

    public static CommandResult clearOutput() {
        return new CommandResult(true, false, false, false, false, List.of());
    }

    public static CommandResult openPreferences() {
        return new CommandResult(false, true, false, false, false, List.of());
    }

    public static CommandResult openHelp() {
        return new CommandResult(false, false, true, false, false, List.of());
    }

    public static CommandResult openAbout() {
        return new CommandResult(false, false, false, true, false, List.of());
    }

    public static CommandResult quit() {
        return new CommandResult(false, false, false, false, true, List.of());
    }
}
