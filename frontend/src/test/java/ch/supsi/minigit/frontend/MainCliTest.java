package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.TerminalViewCli;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// the CLI with the real backend, as the user starts it: the expected messages are in the language of the preferences
class MainCliTest {

    private final InputStream systemIn = System.in;

    private final PrintStream systemOut = System.out;

    @BeforeEach
    @AfterEach
    void resetSingletons() throws Exception {
        // every test starts a new CLI, whose terminal reads the System.in of the test
        BaseFxTest.setSingleton(CliApplication.class, null);
        BaseFxTest.setSingleton(TerminalViewCli.class, null);
        BaseFxTest.setSingleton(CommandExecutionController.class, null);
        BaseFxTest.setSingleton(MiniGitModel.class, null);
    }

    @AfterEach
    void restoreSystemStreams() {
        System.setIn(this.systemIn);
        System.setOut(this.systemOut);
    }

    // starts the CLI with the given input lines and returns what it printed
    private String run(String... lines) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(String.join("\n", lines).getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        MainCli.main(new String[0]);

        System.setOut(this.systemOut);
        return output.toString(StandardCharsets.UTF_8);
    }

    // what the CLI prints: the welcome, every prompt followed by the output of its command (each command has one),
    // then the last prompt, ended by Ctrl+D
    private static String session(String... commandOutputs) {
        StringBuilder session = new StringBuilder(translate("cli.welcome")).append(System.lineSeparator());
        for (String commandOutput : commandOutputs) {
            session.append("minigit> ").append(commandOutput).append(System.lineSeparator());
        }

        return session.append("minigit> ").append(System.lineSeparator()).toString();
    }

    private static String translate(String key, Object... arguments) {
        return MiniGitModel.getInstance().translate(key, arguments);
    }

    @Test
    void theCliStartsWithTheWelcomeInTheLanguageOfThePreferencesAndEndsWithCtrlD() {
        String output = run();

        assertEquals(session(), output);
    }

    @Test
    void helpListsAllTheCommandsIncludingTheOnesOfTheCliOnly() {
        String output = run("help");

        // the synopses of the requirements, never translated
        List<String> synopses = List.of("touch FILE...", "rm FILE...", "ls [-l] FILE...", "commit -m \"message\" FILE...",
                "branch -l", "branch -s", "branch -d BRANCH", "checkout BRANCH", "checkout -b BRANCH", "merge BRANCH",
                "clear", "help");
        assertEquals(session(String.join(System.lineSeparator(), synopses)), output);
    }

    @Test
    void everyRequiredCommandIsKnownByTheCliAndNeedsAnOpenRepository() {
        // Q&A 7: the CLI starts without a repository
        String[] commandLines = {"touch a.txt", "rm a.txt", "ls a.txt", "ls -l a.txt", "commit -m \"message\" a.txt",
                "branch -l", "branch -s", "branch -d dev", "checkout dev", "checkout -b dev", "merge dev"};

        String output = run(commandLines);

        String[] noRepositoryOpen = new String[commandLines.length];
        Arrays.fill(noRepositoryOpen, translate("repository.error.notOpen"));
        assertEquals(session(noRepositoryOpen), output);
    }

    @Test
    void anUnknownCommandIsNotFound() {
        String output = run("push origin main");

        assertEquals(session(translate("command.error.notFound", "push")), output);
    }

    @Test
    void aWrongSyntaxShowsTheUsage() {
        String output = run("touch");

        assertEquals(session(translate("command.error.usage", "touch FILE...")), output);
    }

    @Test
    void clearClearsTheTerminal() {
        String output = run("push", "clear");

        assertTrue(output.endsWith("minigit> \033[H\033[2Jminigit> " + System.lineSeparator()));
    }
}
