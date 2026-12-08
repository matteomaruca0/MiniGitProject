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

    private String answer(String... lines) {
        String typed = Arrays.stream(lines).map(line -> line + "\n").reduce("", String::concat);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8));
        OpenRepositoryViewCli view = new OpenRepositoryViewCli(new CliConsole(input, new PrintStream(output, true, StandardCharsets.UTF_8)) {}) {};

        HashMap<String, Command> commands = new HashMap<>();
        commands.put("openRepositoryCommand", new OpenRepositoryCommand(this.controller));
        view.initialize(commands, this.model);

        view.show();

        return output.toString(StandardCharsets.UTF_8);
    }

    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines);
    }

    @Test
    void theSavedRepositoriesAreNumbered() {
        assertEquals(lines("Number or name?", "1. alpha", "2. beta", "[1-2]> "), answer("1"));
    }

    @Test
    void theNumberOfASavedRepositoryOpensIt() {
        answer(" 2 ");

        verify(this.controller).openRepository("beta");
    }

    @Test
    void theNameOfARepositoryOpensIt() {
        answer("gamma");

        verify(this.controller).openRepository("gamma");
    }

    @Test
    void aNumberThatIsNotInTheListIsAName() {
        answer("3");

        verify(this.controller).openRepository("3");
    }

    @Test
    void withoutSavedRepositoriesTheNameOrThePathIsAsked() {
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
        assertEquals(lines("Number or name?", "1. alpha", "2. beta", "[1-2]> ", ""), answer());
        verifyNoInteractions(this.controller);
    }
}
