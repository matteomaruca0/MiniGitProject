package ch.supsi.minigit.backend.business.interpreter.command;

import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistryInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import ch.supsi.minigit.backend.business.interpreter.ParsedCommand;

import java.util.List;

// help (h in the CLI): shows the commands offered by the client, one per line: the synopsis (never translated)
// and its translated description, e.g. touch FILE... -> Add file(s) to the repository
public class HelpCommand implements InterpreterCommand {

    private static final String SEPARATOR = " -> ";

    private final String name;

    private final CommandRegistryInterface registry;

    private final TranslationsBusinessInterface translationsModel;

    public HelpCommand(String name, CommandRegistryInterface registry, TranslationsBusinessInterface translationsModel) {
        this.name = name;
        this.registry = registry;
        this.translationsModel = translationsModel;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public boolean requiresRepository() {
        return false;
    }

    @Override
    public CommandResult execute(ParsedCommand command, Client client) {
        // the help does not list itself: the user has just typed it
        List<CommandSynopsis> synopses = this.registry.getSynopses(client).stream()
                .filter(synopsis -> !synopsis.getCommand().equals(this.name))
                .toList();

        // the descriptions start in the same column, after the longest synopsis
        int width = synopses.stream()
                .mapToInt(synopsis -> synopsis.toString().length())
                .max()
                .orElse(0);

        return CommandResult.of(synopses.stream()
                .map(synopsis -> String.format("%-" + width + "s", synopsis)
                        + SEPARATOR + this.translationsModel.translate(synopsis.getDescriptionKey()))
                .toList());
    }
}
