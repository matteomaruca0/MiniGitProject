package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class MainCliTest {

    private MiniGitControllerFacadeInterface backend;

    @BeforeEach
    void setUp() {
        this.backend = mock(MiniGitControllerFacadeInterface.class);
        when(this.backend.executeCommand(anyString(), eq(Client.CLI))).thenReturn(CommandResult.none());
    }

    // runs the CLI on the given input lines and returns what it printed
    private String run(String... lines) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Scanner input = new Scanner(String.join("\n", lines));

        MainCli.run(this.backend, input, new PrintStream(output, true, StandardCharsets.UTF_8));

        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void everyLineIsExecutedByTheBackendAsACliCommand() {
        run("touch a.txt", "ls -l a.txt");

        verify(this.backend).executeCommand("touch a.txt", Client.CLI);
        verify(this.backend).executeCommand("ls -l a.txt", Client.CLI);
    }

    // the lines printed by println end with the line separator of the system (\r\n on Windows)
    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines);
    }

    @Test
    void aSuccessfulCommandPrintsOnlyThePrompt() {
        assertEquals(lines("minigit> minigit> ", ""), run("touch a.txt"));
    }

    @Test
    void theOutputIsPrintedOneLinePerLine() {
        when(this.backend.executeCommand("push", Client.CLI)).thenReturn(CommandResult.of("push: command not found"));
        when(this.backend.executeCommand("help", Client.CLI)).thenReturn(CommandResult.of(List.of("clear", "help")));

        assertEquals(lines("minigit> push: command not found", "minigit> clear", "help", "minigit> ", ""), run("push", "help"));
    }

    @Test
    void clearClearsTheScreen() {
        when(this.backend.executeCommand("clear", Client.CLI)).thenReturn(CommandResult.clearOutput());

        assertEquals(lines("minigit> \033[H\033[2Jminigit> ", ""), run("clear"));
    }
}
