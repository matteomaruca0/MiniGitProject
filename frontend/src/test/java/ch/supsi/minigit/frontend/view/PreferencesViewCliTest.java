package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SavePreferencesCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.PreferencesViewCli;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PreferencesViewCliTest {

    // the model and the controller are mocked: the view is tested alone
    private MiniGitModel model;

    private PreferencesEventController controller;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.getLanguage()).thenReturn("en-US");
        when(this.model.getSupportedLanguages()).thenReturn(List.of("en-US", "it-CH"));
        when(this.model.getPersistence()).thenReturn("filesystem");
        when(this.model.getSupportedPersistences()).thenReturn(List.of("filesystem", "database"));
        when(this.model.translate("preferences.question.language")).thenReturn("Language?");
        when(this.model.translate("preferences.question.persistence")).thenReturn("Persistence?");
        when(this.model.translate("preferences.current")).thenReturn("(current)");
        when(this.model.translate("preferences.error.invalidChoice", 2)).thenReturn("1 to 2");

        this.controller = mock(PreferencesEventController.class);
    }

    // shows the questions, like the real controller does, answers them with the given lines and returns what it printed
    private String answer(String... lines) {
        // every answer is ended by Enter, also the empty ones
        String typed = Arrays.stream(lines).map(line -> line + "\n").reduce("", String::concat);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8));
        // the protected constructor of the console is reached through an anonymous subclass
        PreferencesViewCli view = new PreferencesViewCli(new CliConsole(input, new PrintStream(output, true, StandardCharsets.UTF_8)) {});

        HashMap<String, Command> commands = new HashMap<>();
        commands.put("savePreferencesCommand", new SavePreferencesCommand(this.controller));
        view.initialize(commands, this.model);

        view.update();
        view.show();

        return output.toString(StandardCharsets.UTF_8);
    }

    // the lines printed by println end with the line separator of the system (\r\n on Windows)
    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines);
    }

    private static int count(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    @Test
    void theQuestionsShowTheSupportedValuesNumberedWithTheCurrentOneMarked() {
        // the typed answers are not printed: the prompt is followed by the next question
        assertEquals(lines("Language?", "1. en-US (current)", "2. it-CH", "[1-2]> Persistence?",
                "1. filesystem (current)", "2. database", "[1-2]> "), answer("", ""));
    }

    @Test
    void theNumbersChooseTheValues() {
        answer("2", "2");

        verify(this.controller).savePreferences("it-CH", "database");
    }

    @Test
    void nothingKeepsTheCurrentValue() {
        answer("2", "");

        verify(this.controller).savePreferences("it-CH", "filesystem");
    }

    @Test
    void theCurrentValuesAreSavedAlsoIfNothingChanges() {
        // the backend tells the user that the preferences have not changed
        answer("", "");

        verify(this.controller).savePreferences("en-US", "filesystem");
    }

    @Test
    void theSpacesAroundTheNumberAreIgnored() {
        answer(" 2 ", "1");

        verify(this.controller).savePreferences("it-CH", "filesystem");
    }

    @Test
    void aWrongAnswerAsksTheQuestionAgain() {
        String printed = answer("3", "x", "0", "1", "2");

        verify(this.controller).savePreferences("en-US", "database");
        assertEquals(3, count(printed, "1 to 2"));
        assertEquals(4, count(printed, "Language?"));
        assertEquals(1, count(printed, "Persistence?"));
    }

    @Test
    void theEndOfTheInputSavesNothing() {
        // Ctrl+D after the language, then before any answer
        assertTrue(answer("2").endsWith("[1-2]> " + System.lineSeparator()));
        answer();

        verify(this.controller, never()).savePreferences(anyString(), anyString());
    }
}
