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
        List<String> result = this.commandHandler.execute(commandLine);
        return new FeedbackDTO(List.of(), result.getFirst().equals("clear") ? FeedbackType.CLEAR : FeedbackType.INFO);
    }
}
