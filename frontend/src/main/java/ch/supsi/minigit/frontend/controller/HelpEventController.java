package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public interface HelpEventController extends EventController {

    void initialize(DialogView helpView);

    void showHelp();

}
