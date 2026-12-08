package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;

public interface CommandControllerInterface {

    FeedbackDTO executeCommand(String commandLine);
}
