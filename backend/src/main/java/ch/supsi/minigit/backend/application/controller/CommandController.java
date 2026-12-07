package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.interfaces.CommandBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.CommandControllerInterface;
import com.google.inject.Inject;

import java.util.List;

public class CommandController implements CommandControllerInterface {

    private final CommandBusinessInterface commandHandler;

    @Inject
    protected CommandController(CommandBusinessInterface commandHandler) {
        this.commandHandler = commandHandler;
    }

    @Override
    public FeedbackDTO executeCommand(String commandLine) {
        List<String> output = this.commandHandler.execute(commandLine);
        // the marker of the clear command becomes an action: the client clears its output, nothing is shown
        if (output.equals(List.of("clear"))) {
            return new FeedbackDTO(List.of(), FeedbackType.CLEAR);
        }
        return new FeedbackDTO(output, FeedbackType.INFO);
    }
}
