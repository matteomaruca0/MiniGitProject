package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.interfaces.CommandAction;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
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
        assertOutput("usage: about", "about now");
        assertOutput("usage: preferences", "preferences -l");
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
    void theGeneralPurposeCommandsAndPreferencesDoNotNeedARepository() {
        for (Client client : Client.values()) {
            assertEquals(CommandAction.CLEAR_OUTPUT, this.handler.execute("clear", client).action(), "clear in the " + client);
            assertEquals(CommandAction.OPEN_HELP, this.handler.execute("help", client).action(), "help in the " + client);
            assertEquals(CommandAction.OPEN_ABOUT, this.handler.execute("about", client).action(), "about in the " + client);
            assertEquals(CommandAction.OPEN_PREFERENCES, this.handler.execute("preferences", client).action(), "preferences in the " + client);
            assertEquals(CommandAction.QUIT, this.handler.execute("quit", client).action(), "quit in the " + client);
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
    void theShortNamesHAndPAreNotCommands() {
        // the CLI uses the full names, help and preferences
        assertOutput("h: command not found", "h");
        assertOutput("p: command not found", "p");
    }

    // GENERAL PURPOSE COMMANDS

    @Test
    void clearClearsTheOutputWithoutShowingAnything() {
        CommandResult result = this.handler.execute("clear", Client.CLI);

        assertEquals(CommandAction.CLEAR_OUTPUT, result.action());
        assertTrue(result.output().isEmpty());
    }

    // DIALOGS: each client shows them in its own way, the GUI in a dialog, the CLI on the terminal

    @Test
    void helpAboutAndPreferencesOnlyAskTheClientToShowThemInBothClients() {
        for (Client client : Client.values()) {
            assertEquals(CommandResult.openHelp(), this.handler.execute("help", client), "help in the " + client);
            assertEquals(CommandResult.openAbout(), this.handler.execute("about", client), "about in the " + client);
            assertEquals(CommandResult.openPreferences(), this.handler.execute("preferences", client), "preferences in the " + client);
        }
    }

    // QUIT: the client asks the user first if there are unsaved changes

    @Test
    void quitOnlyAsksTheClientToQuitInBothClients() {
        for (Client client : Client.values()) {
            assertEquals(CommandResult.quit(), this.handler.execute("quit", client), "quit in the " + client);
        }
    }

    @Test
    void quitHasNoArguments() {
        assertOutput("usage: quit", "quit now");
    }

    @Test
    void theOtherCommandsDoNotAskForADialog() {
        CommandResult clear = this.handler.execute("clear", Client.GUI);
        CommandResult wrongHelp = this.handler.execute("help touch", Client.GUI);

        for (CommandResult result : List.of(clear, wrongHelp)) {
            assertNotEquals(CommandAction.OPEN_HELP, result.action());
            assertNotEquals(CommandAction.OPEN_ABOUT, result.action());
            assertNotEquals(CommandAction.OPEN_PREFERENCES, result.action());
            assertNotEquals(CommandAction.QUIT, result.action());
        }
    }
}
