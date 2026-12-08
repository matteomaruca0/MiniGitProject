package ch.supsi.minigit.frontend.controller;

import java.util.List;

public interface CommandEventController extends EventController {
    // a VCS command
    void executeCommand(String command);

}
