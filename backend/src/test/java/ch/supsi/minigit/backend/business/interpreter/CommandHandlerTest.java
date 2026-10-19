package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.interpreter.command.ClearCommand;
import ch.supsi.minigit.backend.business.interpreter.command.HelpCommand;
import ch.supsi.minigit.backend.business.interpreter.command.PreferencesCommand;
import ch.supsi.minigit.backend.business.interpreter.command.RepositoryCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommandHandlerTest {

    // a repository command that records its executions, or fails with the given error
    private static class RepositoryCommandFake extends RepositoryCommand {

        private final List<ParsedCommand> executions = new ArrayList<>();

        private MiniGitException error;

        RepositoryCommandFake(String name) {
            super(name);
        }

        @Override
        public CommandResult execute(ParsedCommand command, Client client) {
            if (this.error != null) {
                throw this.error;
            }

            this.executions.add(command);
            return CommandResult.none();
        }
    }

    // no repository is open until a test opens one
    private RepositoryBusinessInterface repositoryModel;

    // the handler with the commands of the requirements
    private CommandHandler handler;

    // the real translations, to check the exact messages of the requirements;
    // the protected constructor is reached through an anonymous subclass
    private static TranslationsBusinessInterface translations(String language) {
        return new TranslationsModel(TranslationsPropertiesDataAccess.getInstance(), language) {};
    }

    @BeforeEach
    void setUp() {
        this.repositoryModel = mock(RepositoryBusinessInterface.class);
        this.handler = new CommandHandler(CommandParser.getInstance(), CommandRegistry.getInstance(), this.repositoryModel, translations("en-US"));
    }

    private void openRepository() {
        when(this.repositoryModel.getCurrentRepository()).thenReturn(new Repository("minigit"));
    }

    // a handler that knows only the given command
    private CommandHandler handlerOf(InterpreterCommand command) {
        CommandRegistry registry = new CommandRegistry();
        registry.register(command);

        return new CommandHandler(CommandParser.getInstance(), registry, this.repositoryModel, translations("en-US"));
    }

    private List<String> output(String commandLine, Client client) {
        return this.handler.execute(commandLine, client).output();
    }

    private void assertOutput(String expectedLine, String commandLine) {
        for (Client client : Client.values()) {
            assertEquals(List.of(expectedLine), output(commandLine, client), commandLine + " in the " + client);
        }
    }

    // FEEDBACK RULES

    @Test
    void anUnknownCommandIsNotFound() {
        assertOutput("push: command not found", "push origin main");
        assertOutput("TOUCH: command not found", "TOUCH a.txt");
    }

    @Test
    void aWrongSyntaxShowsTheUsage() {
        assertOutput("usage: touch FILE...", "touch");
        assertOutput("usage: commit -m \"message\" FILE...", "commit a.txt");
        assertOutput("usage: branch -l | branch -s | branch -d BRANCH", "branch");
        assertOutput("usage: checkout -b BRANCH", "checkout -b");
        assertOutput("usage: clear", "clear now");
        assertOutput("usage: help", "help touch");
    }

    @Test
    void anUnterminatedQuoteIsASyntaxError() {
        assertOutput("syntax error: unclosed quotation marks", "commit -m \"my message a.txt");
    }

    @Test
    void aSuccessfulCommandGivesNoFeedback() {
        RepositoryCommandFake touch = new RepositoryCommandFake("touch");
        this.openRepository();

        CommandResult result = this.handlerOf(touch).execute("touch a.txt \"my file.txt\"", Client.GUI);

        assertEquals(CommandResult.none(), result);
        assertEquals(List.of("a.txt", "my file.txt"), touch.executions.getFirst().arguments());
    }

    @Test
    void aBlankCommandLineGivesNoFeedback() {
        assertEquals(CommandResult.none(), this.handler.execute("   ", Client.GUI));
        assertEquals(CommandResult.none(), this.handler.execute("", Client.CLI));
    }

    @Test
    void theFeedbackIsTranslatedButTheCommandsAreNot() {
        CommandHandler italianHandler = new CommandHandler(CommandParser.getInstance(), CommandRegistry.getInstance(), this.repositoryModel, translations("it-CH"));

        assertEquals(List.of("push: comando non trovato"), italianHandler.execute("push", Client.CLI).output());
        assertEquals(List.of("uso: touch FILE..."), italianHandler.execute("touch", Client.CLI).output());
        assertEquals(List.of("Nessun repository aperto"), italianHandler.execute("touch a.txt", Client.CLI).output());
    }

    @Test
    void theErrorsOfTheExecutionAreTranslated() {
        RepositoryCommandFake rm = new RepositoryCommandFake("rm");
        rm.error = new FileNotFoundException("a.txt");
        this.openRepository();

        assertEquals(List.of("File 'a.txt' not found"), this.handlerOf(rm).execute("rm a.txt", Client.CLI).output());
    }

    // REPOSITORY

    @Test
    void withoutAnOpenRepositoryTheRepositoryCommandsAreNotExecuted() {
        List.of("touch a.txt", "rm a.txt", "commit -m \"message\" a.txt", "branch -l", "branch -s", "branch -d dev",
                        "checkout dev", "checkout -b dev", "merge dev")
                .forEach(commandLine -> assertOutput("No repository is open", commandLine));
        assertEquals(List.of("No repository is open"), output("ls -l a.txt", Client.CLI));
    }

    @Test
    void withoutAnOpenRepositoryTheCommandIsNotExecuted() {
        RepositoryCommandFake touch = new RepositoryCommandFake("touch");

        this.handlerOf(touch).execute("touch a.txt", Client.GUI);

        assertTrue(touch.executions.isEmpty());
    }

    @Test
    void theSyntaxIsCheckedBeforeTheOpenRepository() {
        assertOutput("usage: merge BRANCH", "merge");
    }

    @Test
    void theGeneralPurposeCommandsDoNotNeedARepository() {
        for (Client client : Client.values()) {
            assertTrue(this.handler.execute("clear", client).clearsOutput(), "clear in the " + client);
            assertFalse(output("help", client).isEmpty(), "help in the " + client);
        }
    }

    // ARGUMENTS

    @Test
    void blankNamesAreNotValid() {
        RepositoryCommandFake touch = new RepositoryCommandFake("touch");
        this.openRepository();

        CommandResult result = this.handlerOf(touch).execute("touch a.txt \" \"", Client.GUI);

        assertEquals(List.of("Invalid name ' '"), result.output());
        assertTrue(touch.executions.isEmpty());
    }

    // CLI ONLY

    @Test
    void lsIsNotFoundInTheGui() {
        assertEquals(List.of("ls: command not found"), output("ls a.txt", Client.GUI));

        // also with a wrong syntax: the GUI does not know its usage
        assertEquals(List.of("ls: command not found"), output("ls", Client.GUI));
        assertEquals(List.of("usage: ls [-l] FILE..."), output("ls", Client.CLI));
    }

    @Test
    void preferencesIsNotFoundInTheGui() {
        // the GUI has the preferences dialog
        assertEquals(List.of("preferences: command not found"), output("preferences", Client.GUI));
        assertEquals(List.of("preferences: command not found"), output("preferences -l", Client.GUI));
    }

    @Test
    void theShortNamesHAndPAreNotCommands() {
        // the CLI uses the full names, help and preferences
        assertOutput("h: command not found", "h");
        assertOutput("p: command not found", "p");
    }

    // GENERAL PURPOSE COMMANDS

    @Test
    void clearClearsTheOutputWithoutShowingAnything() {
        CommandResult result = this.handler.execute("clear", Client.CLI);

        assertTrue(result.clearsOutput());
        assertTrue(result.output().isEmpty());
    }

    // the synopses at the start of the lines of the help, without the padding before the descriptions
    private List<String> helpSynopses(String commandLine, Client client) {
        return output(commandLine, client).stream()
                .map(line -> line.substring(0, line.indexOf(" -> ")).stripTrailing())
                .toList();
    }

    @Test
    void helpShowsEveryCommandAlsoTheOnesForTheCliOnly() {
        assertEquals(List.of("touch FILE...", "rm FILE...", "ls [-l] FILE...", "commit -m \"message\" FILE...",
                "branch -l", "branch -s", "branch -d BRANCH", "checkout BRANCH", "checkout -b BRANCH", "merge BRANCH",
                "clear", "help", "preferences"), helpSynopses("help", Client.GUI));
    }

    @Test
    void helpIsTheSameInTheGuiAndInTheCli() {
        assertEquals(output("help", Client.GUI), output("help", Client.CLI));
    }

    // a handler that knows only clear, help and preferences, in the given language
    private CommandHandler generalPurposeHandler(String language) {
        CommandRegistry registry = new CommandRegistry();
        registry.register(new ClearCommand());
        registry.register(new HelpCommand(registry, translations(language)));
        registry.register(new PreferencesCommand());

        return new CommandHandler(CommandParser.getInstance(), registry, this.repositoryModel, translations(language));
    }

    @Test
    void helpDescribesEveryCommandInTheSameColumnAndMarksTheOnesForTheCliOnly() {
        assertEquals(List.of(
                "clear       -> Clear the output area",
                "help        -> Show the available commands",
                "preferences -> Change the preferences (CLI only)"
        ), generalPurposeHandler("en-US").execute("help", Client.GUI).output());
    }

    @Test
    void theDescriptionsOfHelpAreTranslatedButTheSynopsesAreNot() {
        assertEquals(List.of(
                "clear       -> Pulisce l'area di output",
                "help        -> Mostra i comandi disponibili",
                "preferences -> Modifica le preferenze (solo CLI)"
        ), generalPurposeHandler("it-CH").execute("help", Client.CLI).output());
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

    // PREFERENCES

    @Test
    void preferencesAsksTheClientToOpenThePreferencesWithoutARepository() {
        CommandResult result = this.handler.execute("preferences", Client.CLI);

        assertTrue(result.opensPreferences());
        assertFalse(result.clearsOutput());
        assertTrue(result.output().isEmpty());
    }

    @Test
    void theOtherCommandsDoNotOpenThePreferences() {
        assertFalse(this.handler.execute("clear", Client.CLI).opensPreferences());
        assertFalse(this.handler.execute("help", Client.CLI).opensPreferences());
    }
}
