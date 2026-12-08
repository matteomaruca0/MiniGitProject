package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface QuitEventController extends EventController {

    void initialize(DialogView quitView);

    void quit();

    void confirmQuit();

}
