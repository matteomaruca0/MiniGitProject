package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommandControllerTest {

    private CommandBusinessInterface commandHandler;

    private CommandController controller;

    @BeforeEach
    void setUp() {
        this.commandHandler = mock(CommandBusinessInterface.class);
        this.controller = new CommandController(this.commandHandler);
    }

    @Test
    void theOutputOfACommandIsShownAsItIs() {
        when(this.commandHandler.execute("ls")).thenReturn(List.of("a.txt", "b.txt"));

        assertEquals(new FeedbackDTO(List.of("a.txt", "b.txt"), FeedbackType.INFO), this.controller.executeCommand("ls"));
    }

    @Test
    void theClearCommandAsksTheClientToClearItsOutput() {
        when(this.commandHandler.execute("clear")).thenReturn(List.of("clear"));

        assertEquals(new FeedbackDTO(List.of(), FeedbackType.CLEAR), this.controller.executeCommand("clear"));
    }

    @Test
    void aCommandWithoutOutputDoesNotClearTheOutput() {
        when(this.commandHandler.execute("ls")).thenReturn(List.of());

        assertEquals(new FeedbackDTO(List.of(), FeedbackType.INFO), this.controller.executeCommand("ls"));
    }

    @Test
    void theWordClearAmongOtherLinesIsShown() {
        when(this.commandHandler.execute("cat a.txt")).thenReturn(List.of("clear", "more text"));

        assertEquals(new FeedbackDTO(List.of("clear", "more text"), FeedbackType.INFO), this.controller.executeCommand("cat a.txt"));
    }
}
