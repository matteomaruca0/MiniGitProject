package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public class AboutController implements AboutEventController {

    private static AboutController myself;

    // the dialog of the GUI or the terminal of the CLI
    private DialogView aboutView;

    protected AboutController() {}

    public static AboutController getInstance() {
        if (myself == null) {
            myself = new AboutController();
        }

        return myself;
    }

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
