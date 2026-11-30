package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ConfirmQuitCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.QuitEventController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.QuitViewCli;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuitViewCliTest {

    // the model and the controller are mocked: the view is tested alone
    private MiniGitModel model;

    private QuitEventController controller;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.translate("quit.question")).thenReturn("Quit without saving?");
        when(this.model.translate("quit.error.invalidAnswer")).thenReturn("y or n");

        this.controller = mock(QuitEventController.class);
    }

    // shows the question, like the real controller does, answers it with the given lines and returns what it printed
    private String answer(String... lines) {
        String typed = Arrays.stream(lines).map(line -> line + "\n").reduce("", String::concat);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8));
        // the protected constructor of the console is reached through an anonymous subclass
        QuitViewCli view = new QuitViewCli(new CliConsole(input, new PrintStream(output, true, StandardCharsets.UTF_8)) {});

        HashMap<String, Command> commands = new HashMap<>();
        commands.put("confirmQuitCommand", new ConfirmQuitCommand(this.controller));
        view.initialize(commands, this.model);

        view.update();
        view.show();

        return output.toString(StandardCharsets.UTF_8);
    }

    // the lines printed by println end with the line separator of the system (\r\n on Windows)
    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines);
    }

    @Test
    void theQuestionIsAnsweredWithYOrN() {
        // the typed answer is not printed
        assertEquals(lines("Quit without saving?", "[y/n]> "), answer("y"));
    }

    @Test
    void yQuitsWithoutSaving() {
        answer("y");

        verify(this.controller).confirmQuit();
    }

    @Test
    void nGoesBackWithoutQuitting() {
        answer("n");

        verifyNoInteractions(this.controller);
    }

    @Test
    void theCaseAndTheSpacesOfTheAnswerAreIgnored() {
        answer(" Y ");

        verify(this.controller).confirmQuit();
    }

    @Test
    void aWrongAnswerAsksAgain() {
        // nothing is not an answer: losing the unsaved changes must be chosen explicitly
        String printed = answer("", "yes", "n");

        assertEquals(lines("Quit without saving?", "[y/n]> y or n", "[y/n]> y or n", "[y/n]> "), printed);
        verifyNoInteractions(this.controller);
    }

    @Test
    void theEndOfTheInputDoesNotConfirm() {
        // Ctrl+D: the terminal ends right after, at the end of its input
        assertEquals(lines("Quit without saving?", "[y/n]> ", ""), answer());
        verifyNoInteractions(this.controller);
    }
}
