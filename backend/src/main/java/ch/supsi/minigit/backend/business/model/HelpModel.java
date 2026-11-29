package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.HelpBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistry;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistryInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;

import java.util.List;

// the help, built from the commands of the registry: the GUI shows it in its help dialog, the CLI on the terminal;
// the CLI also prints its menu when it starts and the commands on the repository once one is open
public class HelpModel implements HelpBusinessInterface {

    private static final String SEPARATOR = " -> ";

    private static final String CLI_ONLY_KEY = "help.cliOnly";

    private static HelpModel myself;

    private final CommandRegistryInterface registry;

    private final TranslationsBusinessInterface translationsModel;

    protected HelpModel(CommandRegistryInterface registry, TranslationsBusinessInterface translationsModel) {
        this.registry = registry;
        this.translationsModel = translationsModel;
    }

    public static HelpModel getInstance() {
        if (myself == null) {
            myself = new HelpModel(CommandRegistry.getInstance(), TranslationsModel.getInstance());
        }

        return myself;
    }

    @Override
    public List<String> getHelp() {
        // not filtered by the client: the GUI shows also the commands for the CLI only
        return this.format(this.registry.getSynopses(), true);
    }

    @Override
    public List<String> getCliMenu() {
        // every line of the menu is for the CLI only: the mark would be repeated on all of them
        return this.format(this.registry.getSynopses().stream()
                .filter(CommandSynopsis::isCliOnly)
                .toList(), false);
    }

    @Override
    public List<String> getRepositoryHelp() {
        // the commands of the requirements on the open repository, not the save of the menu of the CLI
        return this.format(this.registry.getSynopses().stream()
                .filter(synopsis -> !synopsis.isCliOnly())
                .filter(synopsis -> this.registry.get(synopsis.getCommand())
                        .map(InterpreterCommand::requiresRepository)
                        .orElse(false))
                .toList(), true);
    }

    // one line per synopsis: the descriptions start in the same column, after the longest synopsis
    private List<String> format(List<CommandSynopsis> synopses, boolean markClient) {
        int width = synopses.stream()
                .mapToInt(synopsis -> synopsis.toString().length())
                .max()
                .orElse(0);

        return synopses.stream()
                .map(synopsis -> String.format("%-" + width + "s", synopsis) + SEPARATOR + this.describe(synopsis, markClient))
                .toList();
    }

    private String describe(CommandSynopsis synopsis, boolean markClient) {
        String description = this.translationsModel.translate(synopsis.getDescriptionKey());

        return markClient && synopsis.isCliOnly()
                ? description + " " + this.translationsModel.translate(CLI_ONLY_KEY)
                : description;
    }
}
