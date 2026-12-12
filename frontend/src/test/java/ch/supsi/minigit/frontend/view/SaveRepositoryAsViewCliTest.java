package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.SaveRepositoryAsCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.SaveRepositoryAsViewCli;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class SaveRepositoryAsViewCliTest {

    // the model and the controller are mocked: the view is tested alone
    private MiniGitModel model;

    private RepositoryEventController controller;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.translate("repository.saveAs.question")).thenReturn("Name?");
        when(this.model.translate("repository.overwrite.confirm", "myrepo")).thenReturn("Overwrite myrepo?");
        when(this.model.translate("repository.overwrite.invalidAnswer")).thenReturn("y or n");
        when(this.model.isOpenRepo()).thenReturn(true);

        this.controller = mock(RepositoryEventController.class);
    }

    // shows the question, like the real controller does, answers it with the given lines and returns what it printed
    private String answer(String... lines) {
        String typed = Arrays.stream(lines).map(line -> line + "\n").reduce("", String::concat);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8));
        // the protected constructors of the console and of the view are reached through anonymous subclasses
        SaveRepositoryAsViewCli view = new SaveRepositoryAsViewCli(new CliConsole(input, new PrintStream(output, true, StandardCharsets.UTF_8)) {}) {};

        HashMap<String, Command> commands = new HashMap<>();
        commands.put("saveRepositoryAsCommand", new SaveRepositoryAsCommand(this.controller));
        view.initialize(commands, this.model);

        view.show();

        return output.toString(StandardCharsets.UTF_8);
    }

    // the lines printed by println end with the line separator of the system (\r\n on Windows)
    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines);
    }

    @Test
    void aNewNameSavesTheRepositoryThere() {
        // the typed answer is not printed
        assertEquals(lines("Name?", "> "), answer(" myrepo "));
        verify(this.controller).saveRepositoryAs("myrepo", false);
    }

    @Test
    void anExistingRepositoryIsOverwrittenOnlyIfTheUserConfirms() {
        when(this.model.repositoryExists("myrepo")).thenReturn(true);

        assertEquals(lines("Name?", "> Overwrite myrepo?", "[y/n]> "), answer("myrepo", "y"));
        verify(this.controller).saveRepositoryAs("myrepo", true);
    }

    @Test
    void notOverwritingAsksAnotherName() {
        when(this.model.repositoryExists("myrepo")).thenReturn(true);

        String printed = answer("myrepo", "n", "other");

        assertEquals(lines("Name?", "> Overwrite myrepo?", "[y/n]> Name?", "> "), printed);
        verify(this.controller).saveRepositoryAs("other", false);
        verify(this.controller, never()).saveRepositoryAs(eq("myrepo"), anyBoolean());
    }

    @Test
    void aWrongAnswerToOverwriteAsksAgain() {
        when(this.model.repositoryExists("myrepo")).thenReturn(true);

        String printed = answer("myrepo", "", "yes", "Y");

        assertEquals(lines("Name?", "> Overwrite myrepo?", "[y/n]> y or n", "[y/n]> y or n", "[y/n]> "), printed);
        verify(this.controller).saveRepositoryAs("myrepo", true);
    }

    @Test
    void nothingGoesBackWithoutSaving() {
        answer("");

        verifyNoInteractions(this.controller);
    }

    @Test
    void theEndOfTheInputDoesNotSave() {
        // Ctrl+D: the terminal ends right after, at the end of its input
        assertEquals(lines("Name?", "> ", ""), answer());
        verifyNoInteractions(this.controller);
    }

    @Test
    void theEndOfTheInputBeforeConfirmingDoesNotSave() {
        when(this.model.repositoryExists("myrepo")).thenReturn(true);

        assertEquals(lines("Name?", "> Overwrite myrepo?", "[y/n]> ", ""), answer("myrepo"));
        verify(this.controller, never()).saveRepositoryAs(anyString(), anyBoolean());
    }
}
