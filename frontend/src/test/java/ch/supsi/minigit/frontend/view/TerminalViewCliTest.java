package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteCliCommandCommand;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.command.QuitCommand;
import ch.supsi.minigit.frontend.command.ShowAboutCommand;
import ch.supsi.minigit.frontend.command.SaveRepositoryCommand;
import ch.supsi.minigit.frontend.command.ShowHelpCommand;
import ch.supsi.minigit.frontend.command.ShowOpenRepositoryCommand;
import ch.supsi.minigit.frontend.command.ShowPreferencesCommand;
import ch.supsi.minigit.frontend.command.ShowSaveRepoAsCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.AboutEventController;
import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.controller.HelpEventController;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import ch.supsi.minigit.frontend.controller.QuitEventController;
import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import ch.supsi.minigit.frontend.model.CommandAction;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.TerminalViewCli;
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

    // what the terminal prints when it starts, before the first prompt: the welcome, the menu of the CLI and the hint
    private static final String START = lines("welcome", "n -> new", "q -> quit", "hint");

    // the model and the controller are mocked: the view is tested alone
    private MiniGitModel model;

    private CommandEventController controller;

    private PreferencesEventController preferencesController;

    private HelpEventController helpController;

    private AboutEventController aboutController;

    private QuitEventController quitController;

    private RepositoryEventController repositoryController;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.translate("cli.welcome")).thenReturn("welcome");
        when(this.model.translate("cli.helpHint")).thenReturn("hint");
        when(this.model.translate("cli.repositoryCommands")).thenReturn("repository commands");
        when(this.model.getCliMenu()).thenReturn(List.of("n -> new", "q -> quit"));
        when(this.model.getRepositoryHelp()).thenReturn(List.of("touch FILE... -> add"));
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.empty());
        when(this.model.getCurrentBranchName()).thenReturn(Optional.empty());
        when(this.model.getCurrentCommandOutput()).thenReturn(List.of());

        this.controller = mock(CommandEventController.class);
        this.preferencesController = mock(PreferencesEventController.class);
        this.helpController = mock(HelpEventController.class);
        this.aboutController = mock(AboutEventController.class);
        this.quitController = mock(QuitEventController.class);
        this.repositoryController = mock(RepositoryEventController.class);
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
        commands.put("newRepositoryCommand", new NewRepositoryCommand(this.repositoryController));
        commands.put("showOpenRepositoryCommand", new ShowOpenRepositoryCommand(this.repositoryController));
        commands.put("saveRepositoryCommand", new SaveRepositoryCommand(this.repositoryController));
        commands.put("showSaveRepoAsCommand", new ShowSaveRepoAsCommand(this.repositoryController));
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
    void theTerminalStartsWithTheWelcomeTheMenuOfTheCliTheHintAndThePrompt() {
        assertTrue(run().startsWith(lines("welcome", "n -> new", "q -> quit", "hint", "minigit> ")));
    }

    @Test
    void theEndOfTheInputEndsTheTerminalOnANewLine() {
        // Ctrl+D: no command is executed
        assertEquals(lines(START, "minigit> ", ""), run());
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
        assertEquals(lines(START, "minigit> minigit> ", ""), run("touch a.txt"));
    }

    @Test
    void theOutputOfACommandIsPrintedOneLinePerLineBeforeTheNextPrompt() {
        when(this.model.getCurrentCommandOutput()).thenReturn(List.of("push: command not found"), List.of("main", "dev"));

        assertEquals(lines(START, "minigit> push: command not found", "minigit> main", "dev", "minigit> ", ""),
                run("push", "branch -l"));
    }

    @Test
    void clearDoesNothingInTheCli() {
        // only the GUI clears its output area
        when(this.model.hasClearedOutput()).thenReturn(true);
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.CLEAR_OUTPUT));

        assertEquals(lines(START, "minigit> minigit> ", ""), run("clear"));
    }

    @Test
    void preferencesShowsThePreferencesAfterTheCommand() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_PREFERENCES));

        run("p");

        InOrder inOrder = inOrder(this.controller, this.preferencesController);
        inOrder.verify(this.controller).executeCliCommand("p");
        inOrder.verify(this.preferencesController).showPreferences();
    }

    @Test
    void helpShowsTheHelpAfterTheCommand() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_HELP));

        run("h");

        InOrder inOrder = inOrder(this.controller, this.helpController);
        inOrder.verify(this.controller).executeCliCommand("h");
        inOrder.verify(this.helpController).showHelp();
    }

    @Test
    void aboutShowsTheApplicationInfoAfterTheCommand() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_ABOUT));

        run("a");

        InOrder inOrder = inOrder(this.controller, this.aboutController);
        inOrder.verify(this.controller).executeCliCommand("a");
        inOrder.verify(this.aboutController).showAbout();
    }

    @Test
    void theOtherCommandsDoNotShowAnything() {
        run("touch a.txt", "clear");

        verifyNoInteractions(this.preferencesController, this.helpController, this.aboutController, this.quitController,
                this.repositoryController);
    }

    // REPOSITORY LIFECYCLE: the menu of the CLI does what the file menu of the GUI does

    @Test
    void newCreatesANewRepositoryAfterTheCommand() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.NEW_REPOSITORY));

        run("n");

        InOrder inOrder = inOrder(this.controller, this.repositoryController);
        inOrder.verify(this.controller).executeCliCommand("n");
        inOrder.verify(this.repositoryController).newRepository();
    }

    @Test
    void openAsksWhichRepositoryToOpen() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_REPOSITORY));

        run("o");

        verify(this.repositoryController).showFileChooserDialog();
    }

    @Test
    void saveSavesTheRepository() {
        // the controller asks the name first if the repository was never saved
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.SAVE_REPOSITORY));

        run("s");

        verify(this.repositoryController).saveRepository();
    }

    @Test
    void saveAsAsksTheNameOfTheRepository() {
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.SAVE_REPOSITORY_AS));

        run("sa");

        verify(this.repositoryController).showSaveRepoAsDialog();
    }

    @Test
    void theCommandsOnTheRepositoryArePrintedOnceARepositoryIsOpen() {
        // a new repository, never saved: it has no name yet
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.NEW_REPOSITORY));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));
        doAnswer(invocation -> {
            when(this.model.isOpenRepo()).thenReturn(true);
            return null;
        }).when(this.repositoryController).newRepository();

        assertEquals(lines(START, "minigit> repository commands", "touch FILE... -> add", "minigit(main)> ", ""), run("n"));
    }

    @Test
    void theCommandsOnTheRepositoryAreNotPrintedAgainWhileARepositoryIsOpen() {
        when(this.model.isOpenRepo()).thenReturn(true);
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_REPOSITORY));

        assertEquals(lines(START, "myrepo(main)> myrepo(main)> ", ""), run("o"));
    }

    @Test
    void theCommandsOnTheRepositoryAreNotPrintedIfNoRepositoryIsOpened() {
        // e.g. a repository that cannot be opened
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.OPEN_REPOSITORY));

        assertEquals(lines(START, "minigit> minigit> ", ""), run("o"));
    }

    @Test
    void thePromptShowsTheOpenRepositoryAndItsCurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));

        assertEquals(lines(START, "myrepo(main)> ", ""), run());
    }

    @Test
    void thePromptFollowsTheCurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"), Optional.of("dev"));

        assertEquals(lines(START, "myrepo(main)> myrepo(dev)> ", ""), run("checkout dev"));
    }

    @Test
    void thePromptOfANewRepositoryShowsItsCurrentBranch() {
        // a new repository has a name only once it is saved
        when(this.model.isOpenRepo()).thenReturn(true);
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));

        assertEquals(lines(START, "minigit(main)> ", ""), run());
    }

    @Test
    void thePromptShowsOnlyTheRepositoryWithoutACurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));

        assertEquals(lines(START, "myrepo> ", ""), run());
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
        assertEquals(lines(START, "minigit> "), run("q", "touch a.txt"));
        verify(this.controller).executeCliCommand("q");
        verify(this.controller, never()).executeCliCommand("touch a.txt");
    }

    @Test
    void theTerminalGoesOnIfTheUserDoesNotQuit() {
        // the user did not quit without saving
        when(this.model.getRequestedAction()).thenReturn(Optional.of(CommandAction.QUIT), Optional.empty());

        run("q", "touch a.txt");

        verify(this.quitController).quit();
        verify(this.controller).executeCliCommand("touch a.txt");
    }
}
