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

    private static final String NL = System.lineSeparator();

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

    private MiniGitModel model;

    private CommandEventController controller;

    private Map<CliMenuCommand, Command> menuCommands;

    private TerminalViewCli view;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.empty());
        when(this.model.getCurrentBranchName()).thenReturn(Optional.empty());
        when(this.model.getFeedbackMessages()).thenReturn(List.of("feedback"));

        this.controller = mock(CommandEventController.class);

        this.menuCommands = new EnumMap<>(CliMenuCommand.class);
        for (CliMenuCommand menuCommand : CliMenuCommand.values()) {
            this.menuCommands.put(menuCommand, mock(Command.class));
        }
    }

    private String run(String... lines) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(String.join("\n", lines).getBytes(StandardCharsets.UTF_8));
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

    @Test
    void theTerminalStartsWithTheWelcomeTheMenuOfTheCliTheHintAndThePrompt() {
        assertTrue(run().startsWith(START + "minigit> "));
    }

    @Test
    void theEndOfTheInputEndsTheTerminalOnANewLine() {
        assertEquals(START + "minigit> " + NL, run());
        verifyNoInteractions(this.controller);
    }

    @Test
    void everyOtherLineIsSentToTheControllerInOrder() {
        run("touch a.txt", "ls -l a.txt");

        InOrder inOrder = inOrder(this.controller);
        inOrder.verify(this.controller).executeCommand("touch a.txt");
        inOrder.verify(this.controller).executeCommand("ls -l a.txt");
    }

    @Test
    void aCommandIsFollowedByAnEmptyLineAndTheNextPrompt() {
        assertEquals(START + "minigit> " + NL + "minigit> " + NL, run("touch a.txt"));
    }

    @Test
    void theLinesOfTheMenuAreNotSentToTheController() {
        run("n", "o", "s", "sa", "p", "a");

        verifyNoInteractions(this.controller);
    }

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
        when(this.model.isOpenRepo()).thenReturn(true);
        when(this.model.getCurrentBranchName()).thenReturn(Optional.of("main"));

        assertEquals(START + "minigit(main)> " + NL, run());
    }

    @Test
    void thePromptShowsOnlyTheRepositoryWithoutACurrentBranch() {
        when(this.model.getCurrentRepositoryName()).thenReturn(Optional.of("myrepo"));

        assertEquals(START + "myrepo> " + NL, run());
    }

    @Test
    void quitEndsTheTerminalWithoutReadingTheNextLines() {
        doAnswer(invocation -> {
            this.view.onQuitEvent(new QuitEvent());
            return null;
        }).when(menuCommand(CliMenuCommand.QUIT)).execute();

        assertEquals(START + "minigit> ", run("q", "touch a.txt"));
        verify(menuCommand(CliMenuCommand.QUIT)).execute();
        verifyNoInteractions(this.controller);
    }

    @Test
    void theTerminalGoesOnIfTheUserDoesNotQuit() {
        run("q", "touch a.txt");

        verify(menuCommand(CliMenuCommand.QUIT)).execute();
        verify(this.controller).executeCommand("touch a.txt");
    }
}
