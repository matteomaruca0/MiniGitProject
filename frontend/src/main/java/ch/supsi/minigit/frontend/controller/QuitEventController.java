package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface QuitEventController extends EventController {

    // the view that asks to quit without saving (the dialog of the GUI or the question of the CLI)
    // and the views updated when the application quits
    void initialize(DialogView quitView, List<DataView> views);

    // the quit command, the quit menu or the close button of the GUI: with unsaved changes the user is asked first
    void quit();

    // the user confirmed to quit without saving
    void confirmQuit();

}
