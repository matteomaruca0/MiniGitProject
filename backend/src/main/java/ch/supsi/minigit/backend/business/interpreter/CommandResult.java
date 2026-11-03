package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.CommandAction;
import ch.supsi.minigit.backend.application.interfaces.CommandResultInterface;

import java.util.List;

public record CommandResult(CommandAction action, List<String> output) implements CommandResultInterface {

    public CommandResult {
        if (action == null) {
            throw new IllegalArgumentException("The command action cannot be null");
        }

        if (output == null) {
            throw new IllegalArgumentException("The command output cannot be null");
        }

        output = List.copyOf(output);
    }

    public static CommandResult none() {
        return new CommandResult(CommandAction.NONE, List.of());
    }

    public static CommandResult of(List<String> output) {
        return new CommandResult(CommandAction.NONE, output);
    }

    public static CommandResult of(String line) {
        return of(List.of(line));
    }

    public static CommandResult clearOutput() {
        return new CommandResult(CommandAction.CLEAR_OUTPUT, List.of());
    }

    public static CommandResult openPreferences() {
        return new CommandResult(CommandAction.OPEN_PREFERENCES, List.of());
    }

    public static CommandResult openHelp() {
        return new CommandResult(CommandAction.OPEN_HELP, List.of());
    }

    public static CommandResult openAbout() {
        return new CommandResult(CommandAction.OPEN_ABOUT, List.of());
    }

    public static CommandResult quit() {
        return new CommandResult(CommandAction.QUIT, List.of());
    }

    public static CommandResult createFile() {
        return new CommandResult(CommandAction.CREATE_FILE, List.of());
    }

    public static CommandResult removeFile() {
        return new CommandResult(CommandAction.REMOVE_FILE, List.of());
    }

    public static CommandResult listFile() {
        return new CommandResult(CommandAction.LIST_FILES, List.of());
    }
}