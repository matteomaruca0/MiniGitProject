package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public class HelpController implements HelpEventController {

    private static HelpController myself;

    // the dialog of the GUI or the terminal of the CLI
    private DialogView helpView;

    protected HelpController() {}

    public static HelpController getInstance() {
        if (myself == null) {
            myself = new HelpController();
        }

        return myself;
    }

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
