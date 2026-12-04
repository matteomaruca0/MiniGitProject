package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.application.BackendDiModule;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import ch.supsi.minigit.backend.business.interpreter.command.RepositoryCommand;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import com.google.inject.Guice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommandHandlerTest {

    // the registry with the commands of the requirements, wired as in the application
    private static CommandRegistryInterface requiredCommands() {
        return Guice.createInjector(new BackendDiModule()).getInstance(CommandRegistryInterface.class);
    }

    // a repository command that records its executions, or fails with the given error
    private static class RepositoryCommandFake extends RepositoryCommand {

        private final List<ParsedCommand> executions = new ArrayList<>();

        private MiniGitException error;

        RepositoryCommandFake(String name) {
            super(name);
        }

        @Override
        public List<String> execute(ParsedCommand command) {
            if (this.error != null) {
                throw this.error;
            }

            this.executions.add(command);
            return List.of("None");
        }
    }


    // no repository is open until a test opens one
    private RepositoryBusinessInterface repositoryModel;

    // the handler with the commands of the requirements
    private CommandHandler handler;

    // the real translations, to check the exact messages of the requirements;
    // the protected constructor is reached through an anonymous subclass
    private static TranslationsBusinessInterface translations(String language) {
        return new TranslationsModel(new TranslationsPropertiesDataAccess() {}, language) {};
    }

    @BeforeEach
    void setUp() {
        this.repositoryModel = mock(RepositoryBusinessInterface.class);
        this.handler = new CommandHandler(new CommandParser(), requiredCommands(), this.repositoryModel, translations("en-US"));
    }

    private void openRepository() {
        when(this.repositoryModel.getCurrentRepository()).thenReturn(new Repository("minigit"));
    }

    // a handler that knows only the given command
    private CommandHandler handlerOf(InterpreterCommand command) {
        CommandRegistry registry = new CommandRegistry();
        registry.register(command);

        return new CommandHandler(new CommandParser(), registry, this.repositoryModel, translations("en-US"));
    }

    private List<String> output(String commandLine) {
        return this.handler.execute(commandLine);
    }

    private void assertOutput(String expectedLine, String commandLine) {
        assertEquals(List.of(expectedLine), output(commandLine), commandLine);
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
    }

    @Test
    void anUnterminatedQuoteIsASyntaxError() {
        assertOutput("syntax error: unclosed quotation marks", "commit -m \"my message a.txt");
    }

    @Test
    void aSuccessfulCommandGivesNoFeedback() {
        RepositoryCommandFake touch = new RepositoryCommandFake("touch");
        this.openRepository();

        List<String> result = this.handlerOf(touch).execute("touch a.txt \"my file.txt\"");

        assertEquals("None", result.getFirst());
        assertEquals(List.of("a.txt", "my file.txt"), touch.executions.getFirst().arguments());
    }

    @Test
    void aBlankCommandLineGivesNoFeedback() {
        assertEquals("command.not.found", this.handler.execute("   ").getFirst());
        assertEquals("command.not.found", this.handler.execute("").getFirst());
    }

    @Test
    void theFeedbackIsTranslatedButTheCommandsAreNot() {
        CommandHandler italianHandler = new CommandHandler(new CommandParser(), requiredCommands(), this.repositoryModel, translations("it-CH"));

        assertEquals(List.of("push: comando non trovato"), italianHandler.execute("push"));
        assertEquals(List.of("uso: touch FILE..."), italianHandler.execute("touch"));
        assertEquals(List.of("Nessun repository aperto"), italianHandler.execute("touch a.txt"));
    }

    @Test
    void theErrorsOfTheExecutionAreTranslated() {
        RepositoryCommandFake rm = new RepositoryCommandFake("rm");
        rm.error = new FileNotFoundException("a.txt");
        this.openRepository();

        assertEquals(List.of("File 'a.txt' not found"), this.handlerOf(rm).execute("rm a.txt"));
    }

    // REPOSITORY

    @Test
    void withoutAnOpenRepositoryTheRepositoryCommandsAreNotExecuted() {
        List.of("touch a.txt", "rm a.txt", "commit -m \"message\" a.txt", "branch -l", "branch -s", "branch -d dev",
                        "checkout dev", "checkout -b dev", "merge dev")
                .forEach(commandLine -> assertOutput("No repository is open", commandLine));
        assertEquals(List.of("No repository is open"), output("ls -l a.txt"));
    }

    @Test
    void withoutAnOpenRepositoryTheCommandIsNotExecuted() {
        RepositoryCommandFake touch = new RepositoryCommandFake("touch");

        this.handlerOf(touch).execute("touch a.txt");

        assertTrue(touch.executions.isEmpty());
    }

    @Test
    void theSyntaxIsCheckedBeforeTheOpenRepository() {
        assertOutput("usage: merge BRANCH", "merge");
    }

    //TODO change if we keep this type of commands through the VCS Commands
//    @Test
//    void theGeneralPurposeCommandsAndPreferencesDoNotNeedARepository() {
//        for (Client client : Client.values()) {
//            assertEquals(CommandAction.CLEAR_OUTPUT, this.handler.execute("clear"), "clear in the " + client);
//            assertEquals(CommandAction.OPEN_HELP, this.handler.execute("help", client).action(), "help in the " + client);
//            assertEquals(CommandAction.OPEN_ABOUT, this.handler.execute("about", client).action(), "about in the " + client);
//            assertEquals(CommandAction.OPEN_PREFERENCES, this.handler.execute("preferences", client).action(), "preferences in the " + client);
//            assertEquals(CommandAction.QUIT, this.handler.execute("quit", client).action(), "quit in the " + client);
//        }
//    }

    // ARGUMENTS

    @Test
    void blankNamesAreNotValid() {
        RepositoryCommandFake touch = new RepositoryCommandFake("touch");
        this.openRepository();

        List<String> result = this.handlerOf(touch).execute("touch a.txt \" \"");

        assertEquals(List.of("Invalid name ' '"), result);
        assertTrue(touch.executions.isEmpty());
    }

    // CLI ONLY

    @Test
    void lsIsFoundInBothClients() {
        // the requirements leave ls to the CLI, but the GUI command line offers it too
        assertEquals(List.of("usage: ls [-l] [FILE...]"), output("ls -a"));
        assertEquals(List.of("usage: ls [-l] [FILE...]"), output("ls -a"));
    }

    @Test
    void theMenuOfTheCliIsNotFoundInTheGui() {
        // the GUI has its menu bar
        List.of("n", "o", "s", "sa", "p", "h", "a", "q")
                .forEach(command -> assertOutput(command + ": command not found", command));
    }

    @Test
    void theMenuOfTheCliAsksTheClientToDoItsAction() {
        this.openRepository();

        assertEquals(List.of("new.repository"), this.handler.executeCli("n"));
        assertEquals(List.of("open.repository"), this.handler.executeCli("o"));
        assertEquals(List.of("save.repository"), this.handler.executeCli("s"));
        assertEquals(List.of("save.repository.as"), this.handler.executeCli("sa"));
    }

    @Test
    void theLettersOfTheCliAskTheClientToShowItsQuestionsOrToQuit() {
        assertEquals(List.of("get.preferences"), this.handler.executeCli("p"));
        assertEquals(List.of("get.help"), this.handler.executeCli("h"));
        assertEquals(List.of("get.about"), this.handler.executeCli("a"));
        assertEquals(List.of("quit"), this.handler.executeCli("q"));
        assertEquals(List.of("usage: q"), this.handler.executeCli("q now"));
    }

    @Test
    void theFullNamesOfTheMenuAreNotCommandsInBothClients() {
        // the GUI has its menu bar, the CLI the letters of its menu: the GUI command line is for the filesystem and VCS commands
        for (String command : List.of("help", "about", "preferences", "quit")) {
            assertEquals(List.of(command + ": command not found"), this.handler.execute(command), "GUI " + command);
            assertEquals(List.of(command + ": command not found"), this.handler.executeCli(command), "CLI " + command);
        }
    }

    @Test
    void newAndOpenDoNotNeedARepositoryButSaveDoes() {
        // Q&A 7: the CLI starts without a repository
        assertEquals(List.of("new.repository"), this.handler.executeCli("n"));
        assertEquals(List.of("open.repository"), this.handler.executeCli("o"));
        assertEquals(List.of("No repository is open"), this.handler.executeCli("s"));
        assertEquals(List.of("No repository is open"), this.handler.executeCli("sa"));
    }

    @Test
    void theMenuOfTheCliHasNoArguments() {
        // the CLI asks the name of the repository after the command
        assertEquals(List.of("usage: sa"), this.handler.executeCli("sa myrepo"));
        assertEquals(List.of("usage: o"), this.handler.executeCli("o myrepo"));
    }

    @Test
    void theCliOffersAlsoTheCommandsOfTheGui() {
        assertEquals(List.of("No repository is open"), this.handler.executeCli("touch a.txt"));
        assertEquals(List.of("clear"), this.handler.executeCli("clear"));
        assertEquals(List.of("push: command not found"), this.handler.executeCli("push"));
    }

    //TODO change if we keep this type of commands through the VCS Commands
    // GENERAL PURPOSE COMMANDS

//    @Test
//    void clearClearsTheOutputWithoutShowingAnything() {
//        List<String> result = this.handler.execute("clear");
//
//        assertEquals(CommandAction.CLEAR_OUTPUT, result.action());
//        assertTrue(result.output().isEmpty());
//    }

    // DIALOGS: each client shows them in its own way, the GUI in a dialog, the CLI on the terminal

//    @Test
//    void helpAboutAndPreferencesOnlyAskTheClientToShowThemInBothClients() {
//        for (Client client : Client.values()) {
//            assertEquals(CommandResult.openHelp(), this.handler.execute("help", client), "help in the " + client);
//            assertEquals(CommandResult.openAbout(), this.handler.execute("about", client), "about in the " + client);
//            assertEquals(CommandResult.openPreferences(), this.handler.execute("preferences", client), "preferences in the " + client);
//        }
//    }

    // QUIT: the client asks the user first if there are unsaved changes

//    @Test
//    void quitOnlyAsksTheClientToQuitInBothClients() {
//        for (Client client : Client.values()) {
//            assertEquals(CommandResult.quit(), this.handler.execute("quit", client), "quit in the " + client);
//        }
//    }

//    @Test
//    void quitHasNoArguments() {
//        assertOutput("usage: quit", "quit now");
//    }

//    @Test
//    void theOtherCommandsDoNotAskForADialog() {
//        CommandResult clear = this.handler.execute("clear", Client.GUI);
//        CommandResult wrongHelp = this.handler.execute("help touch", Client.GUI);
//
//        for (CommandResult result : List.of(clear, wrongHelp)) {
//            assertNotEquals(CommandAction.OPEN_HELP, result.action());
//            assertNotEquals(CommandAction.OPEN_ABOUT, result.action());
//            assertNotEquals(CommandAction.OPEN_PREFERENCES, result.action());
//            assertNotEquals(CommandAction.QUIT, result.action());
//        }
//    }
}
