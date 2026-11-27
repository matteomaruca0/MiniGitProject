package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.command.QuitCommand;
import ch.supsi.minigit.frontend.command.ShowAboutCommand;
import ch.supsi.minigit.frontend.command.ShowHelpCommand;
import ch.supsi.minigit.frontend.command.ShowPreferencesCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.AboutEventController;
import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.controller.HelpEventController;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import ch.supsi.minigit.frontend.controller.QuitEventController;
import ch.supsi.minigit.frontend.model.CommandAction;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TerminalViewCliTest {

    // the model and the controller are mocked: the view is tested alone
    private MiniGitModel model;

    private CommandEventController controller;

    private PreferencesEventController preferencesController;

    private HelpEventController helpController;

    private AboutEventController aboutController;

    private QuitEventController quitController;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.translate("cli.welcome")).thenReturn("welcome");
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.empty());
        when(this.model.getCurrentBranchName()).thenReturn(Optional.empty());
        when(this.model.getCurrentCommandOutput()).thenReturn(List.of());

        this.controller = mock(CommandEventController.class);
        this.preferencesController = mock(PreferencesEventController.class);
        this.helpController = mock(HelpEventController.class);
        this.aboutController = mock(AboutEventController.class);
        this.quitController = mock(QuitEventController.class);
    }

    // runs the terminal on the given input lines and returns what it printed
    private String run(String... lines) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(String.join("\n", lines).getBytes(StandardCharsets.UTF_8));
        // the protected constructor of the console is reached through an anonymous subclass
        TerminalViewCli view = new TerminalViewCli(new CliConsole(input, new PrintStream(output, true, StandardCharsets.UTF_8)) {});

        HashMap<String, Command> commands = new HashMap<>();
        commands.put("executeCliCommandCommand", new ExecuteCliCommandCommand(this.controller));
        commands.put("showPreferencesCommand", new ShowPreferencesCommand(this.preferencesController));
        commands.put("showHelpCommand", new ShowHelpCommand(this.helpController));
        commands.put("showAboutCommand", new ShowAboutCommand(this.aboutController));
        commands.put("quitCommand", new QuitCommand(this.quitController));
        view.initialize(commands, this.model);

        // like the real controller, the mocked one updates the view after every command
        doAnswer(invocation -> {
            view.update();
            return null;
        }).when(this.controller).executeCliCommand(anyString());

        view.run();

        return output.toString(StandardCharsets.UTF_8);
    }

    // the lines printed by println end with the line separator of the system (\r\n on Windows)
    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines);
    }

    @Test
    void theTerminalStartsWithTheWelcomeAndThePrompt() {
        assertTrue(run().startsWith(lines("welcome", "minigit> ")));
    }

    @Test
    void theEndOfTheInputEndsTheTerminalOnANewLine() {
        // Ctrl+D: no command is executed
        assertEquals(lines("welcome", "minigit> ", ""), run());
        verifyNoInteractions(this.controller);
    }

    @Test
    void everyLineIsSentToTheControllerInOrder() {
        run("touch a.txt", "ls -l a.txt");

        InOrder inOrder = inOrder(this.controller);
        inOrder.verify(this.controller).executeCliCommand("touch a.txt");
        inOrder.verify(this.controller).executeCliCommand("ls -l a.txt");
    }

    @Test
    void aSuccessfulCommandPrintsOnlyTheNextPrompt() {
        assertEquals(lines("welcome", "minigit> minigit> ", ""), run("touch a.txt"));
    }

    @Test
    void theOutputOfACommandIsPrintedOneLinePerLineBeforeTheNextPrompt() {
        when(this.model.getCurrentCommandOutput()).thenReturn(List.of("push: command not found"), List.of("main", "dev"));

        assertEquals(lines("welcome", "minigit> push: command not found", "minigit> main", "dev", "minigit> ", ""),
                run("push", "branch -l"));
    }

    @Test
    void clearClearsTheScreen() {
        when(this.model.hasClearedOutput()).thenReturn(true);
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.CLEAR_OUTPUT));

        assertEquals(lines("welcome", "minigit> \033[H\033[2Jminigit> ", ""), run("clear"));
    }

    @Test
    void preferencesShowsThePreferencesAfterTheCommand() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_PREFERENCES));

        run("preferences");

        InOrder inOrder = inOrder(this.controller, this.preferencesController);
        inOrder.verify(this.controller).executeCliCommand("preferences");
        inOrder.verify(this.preferencesController).showPreferences();
    }

    @Test
    void helpShowsTheHelpAfterTheCommand() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_HELP));

        run("help");

        InOrder inOrder = inOrder(this.controller, this.helpController);
        inOrder.verify(this.controller).executeCliCommand("help");
        inOrder.verify(this.helpController).showHelp();
    }

    @Test
    void aboutShowsTheApplicationInfoAfterTheCommand() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_ABOUT));

        run("about");

        InOrder inOrder = inOrder(this.controller, this.aboutController);
        inOrder.verify(this.controller).executeCliCommand("about");
        inOrder.verify(this.aboutController).showAbout();
    }

    @Test
    void theOtherCommandsDoNotShowAnything() {
        run("touch a.txt", "clear");

        verifyNoInteractions(this.preferencesController, this.helpController, this.aboutController, this.quitController);
    }

    @Test
    void thePromptShowsTheOpenRepositoryAndItsCurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));

        assertEquals(lines("welcome", "myrepo(main)> ", ""), run());
    }

    @Test
    void thePromptFollowsTheCurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"), Optional.of("dev"));

        assertEquals(lines("welcome", "myrepo(main)> myrepo(dev)> ", ""), run("checkout dev"));
    }

    @Test
    void thePromptShowsOnlyTheRepositoryWithoutACurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));

        assertEquals(lines("welcome", "myrepo> ", ""), run());
    }

    // QUIT

    @Test
    void quitEndsTheTerminalWithoutReadingTheNextLines() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.QUIT));
        // the quit controller quits: there are no unsaved changes, or the user confirmed
        doAnswer(invocation -> {
            when(this.model.isQuitting()).thenReturn(true);
            return null;
        }).when(this.quitController).quit();

        // the line of the prompt was ended by the Enter of quit
        assertEquals(lines("welcome", "minigit> "), run("quit", "touch a.txt"));
        verify(this.controller).executeCliCommand("quit");
        verify(this.controller, never()).executeCliCommand("touch a.txt");
    }

    @Test
    void theTerminalGoesOnIfTheUserDoesNotQuit() {
        // the user did not quit without saving
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.QUIT), Optional.empty());

        run("quit", "touch a.txt");

        verify(this.quitController).quit();
        verify(this.controller).executeCliCommand("touch a.txt");
    }
}
