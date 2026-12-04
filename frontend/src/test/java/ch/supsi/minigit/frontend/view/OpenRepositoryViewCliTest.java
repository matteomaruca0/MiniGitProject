package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.OpenRepositoryCommand;
import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.RepositoryEventController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.OpenRepositoryViewCli;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpenRepositoryViewCliTest {

    // the model and the controller are mocked: the view is tested alone
    private MiniGitModel model;

    private RepositoryEventController controller;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.translate("repository.open.question.list")).thenReturn("Number or name?");
        when(this.model.translate("repository.open.question.name")).thenReturn("Name or path?");
        when(this.model.listSavedRepositories()).thenReturn(List.of("alpha", "beta"));

        this.controller = mock(RepositoryEventController.class);
    }

    // shows the question, like the real controller does, answers it with the given lines and returns what it printed
    private String answer(String... lines) {
        String typed = Arrays.stream(lines).map(line -> line + "\n").reduce("", String::concat);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8));
        // the protected constructor of the console is reached through an anonymous subclass
        OpenRepositoryViewCli view = new OpenRepositoryViewCli(new CliConsole(input, new PrintStream(output, true, StandardCharsets.UTF_8)) {});

        HashMap<String, Command> commands = new HashMap<>();
        commands.put("openRepositoryCommand", new OpenRepositoryCommand(this.controller));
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
    void theSavedRepositoriesAreNumbered() {
        // Q&A 8: the typed answer is not printed
        assertEquals(lines("Number or name?", "1. alpha", "2. beta", "[1-2]> "), answer("1"));
    }

    @Test
    void theNumberOfASavedRepositoryOpensIt() {
        answer(" 2 ");

        verify(this.controller).openRepository("beta");
    }

    @Test
    void theNameOfARepositoryOpensIt() {
        // the user remembers the name of the repository (Q&A 8)
        answer("gamma");

        verify(this.controller).openRepository("gamma");
    }

    @Test
    void aNumberThatIsNotInTheListIsAName() {
        // the backend gives the feedback if it is not saved
        answer("3");

        verify(this.controller).openRepository("3");
    }

    @Test
    void withoutSavedRepositoriesTheNameOrThePathIsAsked() {
        // the file system lists no repository: the user types the path of the file
        when(this.model.listSavedRepositories()).thenReturn(List.of());

        assertEquals(lines("Name or path?", "> "), answer("/tmp/myrepo.json"));
        verify(this.controller).openRepository("/tmp/myrepo.json");
    }

    @Test
    void nothingGoesBackWithoutOpening() {
        answer("");

        verifyNoInteractions(this.controller);
    }

    @Test
    void theEndOfTheInputDoesNotOpen() {
        // Ctrl+D: the terminal ends right after, at the end of its input
        assertEquals(lines("Number or name?", "1. alpha", "2. beta", "[1-2]> ", ""), answer());
        verifyNoInteractions(this.controller);
    }
}
