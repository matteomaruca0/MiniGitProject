package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public interface AboutEventController extends EventController {

    // the view that shows the application info (the dialog of the GUI or the terminal of the CLI)
    void initialize(DialogView aboutView);

    void showAbout();

}
