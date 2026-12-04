package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.HelpBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistryInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.InterpreterCommand;
import com.google.inject.Inject;

import java.util.List;

// the help, built from the commands of the registry: the GUI shows it in its help dialog, the CLI on the terminal;
// the CLI also prints its menu when it starts and the commands on the repository once one is open
public class HelpModel implements HelpBusinessInterface {

    private static final String SEPARATOR = " -> ";

    private final CommandRegistryInterface registry;

    private final TranslationsBusinessInterface translationsModel;

    @Inject
    protected HelpModel(CommandRegistryInterface registry, TranslationsBusinessInterface translationsModel) {
        this.registry = registry;
        this.translationsModel = translationsModel;
    }

    @Override
    public List<String> getHelp() {
        List<CommandSynopsis> synopses = this.registry.getSynopses();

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

        return description;
    }
}
