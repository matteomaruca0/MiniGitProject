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

    // the registry with the commands of the requirements, wired as in the application
    private static CommandRegistryInterface requiredCommands() {
        return Guice.createInjector(new BackendDiModule()).getInstance(CommandRegistryInterface.class);
    }

    // the real translations, to check the exact descriptions;
    // the protected constructor is reached through an anonymous subclass
    private static TranslationsBusinessInterface translations(String language) {
        return new TranslationsModel(new TranslationsPropertiesDataAccess() {}, language) {};
    }

    // the help of a registry that knows only clear, h (for the CLI only) and ls, in the given language;
    // the protected constructor of the empty registry is reached through an anonymous subclass
    private static HelpModel helpModel(String language) {
        CommandRegistry registry = new CommandRegistry() {};
        registry.register(new ClearCommand());
        registry.register(new HelpCommand());
        registry.register(new NotImplementedCommand("ls"));

        return new HelpModel(registry, translations(language));
    }

    @Test
    void theHelpShowsEveryCommand() {
        HelpModel helpModel = new HelpModel(requiredCommands(), translations("en-US"));

        // the synopses at the start of the lines, without the padding before the descriptions
        List<String> synopses = helpModel.getHelp().stream()
                .map(line -> line.substring(0, line.indexOf(" -> ")).stripTrailing())
                .toList();

        assertEquals(List.of("touch FILE...", "rm FILE...", "ls [-l] [FILE...]", "cat FILE...", "commit -m \"message\" FILE...",
                "branch -l", "branch -s", "branch -d BRANCH", "checkout BRANCH", "checkout -b BRANCH", "merge BRANCH",
                "clear", "n", "o", "s", "sa", "p", "h", "a", "q"), synopses);
    }

    @Test
    void theCommandsForTheCliOnlyAreMarkedInTheHelp() {
        HelpModel helpModel = new HelpModel(requiredCommands(), translations("en-US"));

        assertTrue(helpModel.getHelp().stream().anyMatch(line -> line.matches("sa +-> Save the repository with a name \\(CLI only\\)")));
        assertTrue(helpModel.getHelp().stream().anyMatch(line -> line.matches("touch FILE\\.\\.\\. +-> Add file\\(s\\) to the repository")));
    }

    @Test
    void theMenuOfTheCliHasOnlyTheCommandsForTheCliOnlyWithoutTheMark() {
        HelpModel helpModel = new HelpModel(requiredCommands(), translations("en-US"));

        assertEquals(List.of(
                "n  -> Create a new repository",
                "o  -> Open a saved repository",
                "s  -> Save the repository (asks its name if it was never saved)",
                "sa -> Save the repository with a name",
                "p  -> Change the preferences",
                "h  -> Show the available commands",
                "a  -> Show the application info",
                "q  -> Quit the application"
        ), helpModel.getCliMenu());
    }

    @Test
    void theRepositoryHelpHasTheCommandsOnTheOpenRepositoryOfBothClients() {
        HelpModel helpModel = new HelpModel(requiredCommands(), translations("en-US"));

        List<String> synopses = helpModel.getRepositoryHelp().stream()
                .map(line -> line.substring(0, line.indexOf(" -> ")).stripTrailing())
                .toList();

        // neither the general purpose commands nor the save of the menu of the CLI
        assertEquals(List.of("touch FILE...", "rm FILE...", "ls [-l] [FILE...]", "cat FILE...", "commit -m \"message\" FILE...",
                "branch -l", "branch -s", "branch -d BRANCH", "checkout BRANCH", "checkout -b BRANCH", "merge BRANCH"), synopses);
    }

    @Test
    void theHelpDescribesEveryCommandInTheSameColumn() {
        assertEquals(List.of(
                "clear             -> Clear the output area",
                "h                 -> Show the available commands (CLI only)",
                "ls [-l] [FILE...] -> List file(s) in the repository"
        ), helpModel("en-US").getHelp());
    }

    @Test
    void theDescriptionsAreTranslatedButTheSynopsesAreNot() {
        assertEquals(List.of(
                "clear             -> Pulisce l'area di output",
                "h                 -> Mostra i comandi disponibili (solo CLI)",
                "ls [-l] [FILE...] -> Elenca i file del repository"
        ), helpModel("it-CH").getHelp());
    }

    @Test
    void everySynopsisHasADescriptionInEveryLanguage() {
        for (String language : List.of("en-US", "it-CH")) {
            TranslationsBusinessInterface translations = translations(language);

            for (CommandSynopsis synopsis : CommandSynopsis.values()) {
                // a missing translation is shown as its key
                String key = synopsis.getDescriptionKey();
                assertNotEquals(key, translations.translate(key), key + " in " + language);
            }
        }
    }
}
