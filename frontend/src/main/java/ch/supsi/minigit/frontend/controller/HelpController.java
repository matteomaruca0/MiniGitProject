package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public class HelpController implements HelpEventController {

    // the dialog of the GUI or the terminal of the CLI
    private DialogView helpView;

    protected HelpController() {}

    @Override
    public void initialize(DialogView helpView) {
        this.helpView = helpView;
    }

    @Override
    public void showHelp() {
        // the view reads the help from the model every time it is shown
        this.helpView.update();
        this.helpView.show();
    }

}
