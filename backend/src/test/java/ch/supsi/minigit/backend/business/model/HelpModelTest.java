package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.BackendDiModule;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistry;
import ch.supsi.minigit.backend.business.interpreter.CommandRegistryInterface;
import ch.supsi.minigit.backend.business.interpreter.CommandSynopsis;
import ch.supsi.minigit.backend.business.interpreter.command.ClearCommand;
import ch.supsi.minigit.backend.business.interpreter.command.HelpCommand;
import ch.supsi.minigit.backend.business.interpreter.command.NotImplementedCommand;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import com.google.inject.Guice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HelpModelTest {

    private static CommandRegistryInterface requiredCommands() {
        return Guice.createInjector(new BackendDiModule()).getInstance(CommandRegistryInterface.class);
    }

    private static TranslationsBusinessInterface translations(String language) {
        return new TranslationsModel(new TranslationsPropertiesDataAccess() {}, language) {};
    }

    private static HelpModel helpModel(String language) {
        HelpModel helpModel = new HelpModel(requiredCommands(), translations("en-US"));

        CommandRegistry registry = new CommandRegistry() {};
        registry.register(new ClearCommand());
        registry.register(new HelpCommand(helpModel));
        registry.register(new NotImplementedCommand("ls"));

        return new HelpModel(registry, translations(language));
    }

    @Test
    void theHelpShowsEveryCommand() {
        HelpModel helpModel = new HelpModel(requiredCommands(), translations("en-US"));

        List<String> synopses = helpModel.getHelp().stream()
                .map(line -> line.substring(0, line.indexOf(" -> ")).stripTrailing())
                .toList();

        assertEquals(List.of("touch FILE...", "rm FILE...", "ls [-l] [FILE...]", "cat FILE...", "commit -m \"message\" FILE...",
                "branch -l", "branch -s", "branch -d BRANCH", "checkout BRANCH", "checkout -b BRANCH", "merge BRANCH",
                "clear", "help"), synopses);
    }

    @Test
    void theHelpDescribesEveryCommandInTheSameColumn() {
        assertEquals(List.of(
                "clear             -> Clear the output area",
                "help              -> Show the available commands",
                "ls [-l] [FILE...] -> List file(s) in the repository"
        ), helpModel("en-US").getHelp());
    }

    @Test
    void theDescriptionsAreTranslatedButTheSynopsesAreNot() {
        assertEquals(List.of(
                "clear             -> Pulisce l'area di output",
                "help              -> Mostra i comandi disponibili",
                "ls [-l] [FILE...] -> Elenca i file del repository"
        ), helpModel("it-CH").getHelp());
    }

    @Test
    void everySynopsisHasADescriptionInEveryLanguage() {
        for (String language : List.of("en-US", "it-CH")) {
            TranslationsBusinessInterface translations = translations(language);

            for (CommandSynopsis synopsis : CommandSynopsis.values()) {
                String key = synopsis.getDescriptionKey();
                assertNotEquals(key, translations.translate(key), key + " in " + language);
            }
        }
    }
}
