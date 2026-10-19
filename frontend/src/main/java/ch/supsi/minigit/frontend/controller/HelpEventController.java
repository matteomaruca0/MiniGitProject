package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public interface HelpEventController extends EventController {

    // the view that shows the help (the dialog of the GUI or the terminal of the CLI)
    void initialize(DialogView helpView);

    void showHelp();

}
