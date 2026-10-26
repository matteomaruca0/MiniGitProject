package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.HelpBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistry;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistryInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;

import java.util.List;

// the help, built from the commands of the registry: the GUI shows it in its help dialog, the CLI on the terminal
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
        List<CommandSynopsis> synopses = this.registry.getSynopses();

        // the descriptions start in the same column, after the longest synopsis
        int width = synopses.stream()
                .mapToInt(synopsis -> synopsis.toString().length())
                .max()
                .orElse(0);

        return synopses.stream()
                .map(synopsis -> String.format("%-" + width + "s", synopsis) + SEPARATOR + this.describe(synopsis))
                .toList();
    }

    private String describe(CommandSynopsis synopsis) {
        String description = this.translationsModel.translate(synopsis.getDescriptionKey());

        return synopsis.isCliOnly() ? description + " " + this.translationsModel.translate(CLI_ONLY_KEY) : description;
    }
}
