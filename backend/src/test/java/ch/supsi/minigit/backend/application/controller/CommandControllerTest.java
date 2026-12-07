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

    // the command handler is mocked: only the conversion of its output into the DTO is tested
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

    // the marker of the clear command is an action for the client, never a text to show
    @Test
    void theClearCommandAsksTheClientToClearItsOutput() {
        when(this.commandHandler.execute("clear")).thenReturn(List.of("clear"));

        assertEquals(new FeedbackDTO(List.of(), FeedbackType.CLEAR), this.controller.executeCommand("clear"));
    }

    // e.g. ls in a branch without files, or branch -s without changes: nothing to show, the output is not cleared
    @Test
    void aCommandWithoutOutputDoesNotClearTheOutput() {
        when(this.commandHandler.execute("ls")).thenReturn(List.of());

        assertEquals(new FeedbackDTO(List.of(), FeedbackType.INFO), this.controller.executeCommand("ls"));
    }

    // only the marker alone is the clear action: e.g. cat of a file with the text "clear" is shown
    @Test
    void theWordClearAmongOtherLinesIsShown() {
        when(this.commandHandler.execute("cat a.txt")).thenReturn(List.of("clear", "more text"));

        assertEquals(new FeedbackDTO(List.of("clear", "more text"), FeedbackType.INFO), this.controller.executeCommand("cat a.txt"));
    }
}
