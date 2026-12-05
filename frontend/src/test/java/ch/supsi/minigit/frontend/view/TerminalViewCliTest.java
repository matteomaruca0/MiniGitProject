package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteVCSCommandCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.event.QuitEvent;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.CliMenuCommand;
import ch.supsi.minigit.frontend.view.CLI.TerminalViewCli;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TerminalViewCliTest {

    // the lines printed by println end with the line separator of the system (\r\n on Windows)
    private static final String NL = System.lineSeparator();

    // what the terminal prints when it starts, before the first prompt: the welcome, the menu of the CLI
    // (the translations are mocked: every description is its key), the hint and an empty line
    private static final String START = lines("cli.welcome",
            "n  -> help.new.repository",
            "o  -> help.open.repository",
            "s  -> help.save.repository",
            "sa -> help.save.repository.as",
            "p  -> help.preferences",
            "a  -> help.about",
            "q  -> help.quit",
            "cli.helpHint",
            "");

    // the model and the controller are mocked: the view is tested alone
    private MiniGitModel model;

    private CommandEventController controller;

    // the mocked Command of every entry of the menu of the CLI
    private Map<CliMenuCommand, Command> menuCommands;

    // the terminal of the last run, e.g. to notify it the quit
    private TerminalViewCli view;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.empty());
        when(this.model.getCurrentBranchName()).thenReturn(Optional.empty());
        // the feedback of the previous commands: the terminal is not cleared
        when(this.model.getFeedbackMessages()).thenReturn(List.of("feedback"));

        this.controller = mock(CommandEventController.class);

        this.menuCommands = new EnumMap<>(CliMenuCommand.class);
        for (CliMenuCommand menuCommand : CliMenuCommand.values()) {
            this.menuCommands.put(menuCommand, mock(Command.class));
        }
    }

    // runs the terminal on the given input lines and returns what it printed
    private String run(String... lines) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(String.join("\n", lines).getBytes(StandardCharsets.UTF_8));
        // the protected constructors of the console and of the view are reached through anonymous subclasses
        this.view = new TerminalViewCli(new CliConsole(input, new PrintStream(output, true, StandardCharsets.UTF_8)) {}) {};

        HashMap<String, Command> commands = new HashMap<>();
        commands.put("executeVCSCommandCommand", new ExecuteVCSCommandCommand(this.controller));
        this.menuCommands.forEach((menuCommand, command) -> commands.put(menuCommand.getCommandName(), command));
        this.view.initialize(commands, this.model);

        this.view.run();

        return output.toString(StandardCharsets.UTF_8);
    }

    private static String lines(String... lines) {
        return String.join(NL, lines) + NL;
    }

    private Command menuCommand(CliMenuCommand menuCommand) {
        return this.menuCommands.get(menuCommand);
    }

    // START

    @Test
    void theTerminalStartsWithTheWelcomeTheMenuOfTheCliTheHintAndThePrompt() {
        assertTrue(run().startsWith(START + "minigit> "));
    }

    @Test
    void theEndOfTheInputEndsTheTerminalOnANewLine() {
        // Ctrl+D: no command is executed
        assertEquals(START + "minigit> " + NL, run());
        verifyNoInteractions(this.controller);
    }

    // VCS COMMANDS

    @Test
    void everyOtherLineIsSentToTheControllerInOrder() {
        run("touch a.txt", "ls -l a.txt");

        InOrder inOrder = inOrder(this.controller);
        inOrder.verify(this.controller).executeCommand("touch a.txt");
        inOrder.verify(this.controller).executeCommand("ls -l a.txt");
    }

    @Test
    void aCommandIsFollowedByAnEmptyLineAndTheNextPrompt() {
        // the output of the command is printed by the user feedback view, notified by the model
        assertEquals(START + "minigit> " + NL + "minigit> " + NL, run("touch a.txt"));
    }

    @Test
    void theLinesOfTheMenuAreNotSentToTheController() {
        run("n", "o", "s", "sa", "p", "a");

        verifyNoInteractions(this.controller);
    }

    // MENU OF THE CLI: it does what the menus of the GUI do

    @Test
    void everyLetterOfTheMenuExecutesItsCommand() {
        run("n", "o", "s", "sa", "p", "a");

        for (CliMenuCommand menuCommand : List.of(CliMenuCommand.NEW_REPOSITORY, CliMenuCommand.OPEN_REPOSITORY,
                CliMenuCommand.SAVE_REPOSITORY, CliMenuCommand.SAVE_REPOSITORY_AS, CliMenuCommand.PREFERENCES,
                CliMenuCommand.ABOUT)) {
            verify(menuCommand(menuCommand)).execute();
        }
        verify(menuCommand(CliMenuCommand.QUIT), never()).execute();
    }

    @Test
    void theLettersOfTheMenuIgnoreTheSpacesAround() {
        run("  sa ");

        verify(menuCommand(CliMenuCommand.SAVE_REPOSITORY_AS)).execute();
        verify(menuCommand(CliMenuCommand.SAVE_REPOSITORY), never()).execute();
    }

    @Test
    void theLettersOfTheMenuAreCaseSensitive() {
        run("N");

        verify(menuCommand(CliMenuCommand.NEW_REPOSITORY), never()).execute();
        verify(this.controller).executeCommand("N");
    }

    // PROMPT

    @Test
    void thePromptShowsTheOpenRepositoryAndItsCurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));

        assertEquals(START + "myrepo(main)> " + NL, run());
    }

    @Test
    void thePromptFollowsTheCurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"), Optional.of("dev"));

        assertEquals(START + "myrepo(main)> " + NL + "myrepo(dev)> " + NL, run("checkout dev"));
    }

    @Test
    void thePromptOfANewRepositoryShowsItsCurrentBranch() {
        // a new repository has a name only once it is saved
        when(this.model.isOpenRepo()).thenReturn(true);
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));

        assertEquals(START + "minigit(main)> " + NL, run());
    }

    @Test
    void thePromptShowsOnlyTheRepositoryWithoutACurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));

        assertEquals(START + "myrepo> " + NL, run());
    }

    // QUIT

    @Test
    void quitEndsTheTerminalWithoutReadingTheNextLines() {
        // the quit command quits (no unsaved changes, or the user confirmed): the model notifies the terminal
        doAnswer(invocation -> {
            this.view.onQuitEvent(new QuitEvent());
            return null;
        }).when(menuCommand(CliMenuCommand.QUIT)).execute();

        // the line of the prompt was ended by the Enter of quit
        assertEquals(START + "minigit> ", run("q", "touch a.txt"));
        verify(menuCommand(CliMenuCommand.QUIT)).execute();
        verifyNoInteractions(this.controller);
    }

    @Test
    void theTerminalGoesOnIfTheUserDoesNotQuit() {
        // the user did not quit without saving: no quit event
        run("q", "touch a.txt");

        verify(menuCommand(CliMenuCommand.QUIT)).execute();
        verify(this.controller).executeCommand("touch a.txt");
    }
}
