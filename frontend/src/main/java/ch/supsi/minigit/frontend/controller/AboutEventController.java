package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public interface AboutEventController extends EventController {

    void initialize(DialogView aboutView);

    void showAbout();

}
