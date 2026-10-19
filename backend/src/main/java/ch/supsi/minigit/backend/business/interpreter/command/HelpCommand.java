package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistryInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// help: shows every command, the same in the GUI and in the CLI, one per line: the synopsis (never translated)
// and its translated description, e.g. touch FILE... -> Add file(s) to the repository;
// the commands for the CLI only are marked, e.g. ls [-l] FILE... -> List file(s) in the repository (CLI only)
public class HelpCommand implements InterpreterCommand {

    private static final String SEPARATOR = " -> ";

    private static final String CLI_ONLY_KEY = "help.cliOnly";

    private final CommandRegistryInterface registry;

    private final TranslationsBusinessInterface translationsModel;

    public HelpCommand(CommandRegistryInterface registry, TranslationsBusinessInterface translationsModel) {
        this.registry = registry;
        this.translationsModel = translationsModel;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        // not filtered by the client: the GUI shows also the commands for the CLI only
        List<CommandSynopsis> synopses = this.registry.getSynopses();

        // the descriptions start in the same column, after the longest synopsis
        int width = synopses.stream()
                .mapToInt(synopsis -> synopsis.toString().length())
                .max()
                .orElse(0);

        return CommandResult.of(synopses.stream()
                .map(synopsis -> String.format("%-" + width + "s", synopsis) + SEPARATOR + this.describe(synopsis))
                .toList());
    }

    private String describe(CommandSynopsis synopsis) {
        String description = this.translationsModel.translate(synopsis.getDescriptionKey());

        return synopsis.isCliOnly() ? description + " " + this.translationsModel.translate(CLI_ONLY_KEY) : description;
    }
}
