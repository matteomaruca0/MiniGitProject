package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public class AboutController implements AboutEventController {

    // the dialog of the GUI or the terminal of the CLI
    private DialogView aboutView;

    protected AboutController() {}

    @Override
    public void initialize(DialogView aboutView) {
        this.aboutView = aboutView;
    }

    @Override
    public void showAbout() {
        this.aboutView.update();
        this.aboutView.show();
    }

}
