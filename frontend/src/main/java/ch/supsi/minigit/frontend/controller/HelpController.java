package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public class HelpController implements HelpEventController {

    private DialogView helpView;

    protected HelpController() {}

    @Override
    public void initialize(DialogView helpView) {
        this.helpView = helpView;
    }

    @Override
    public void showHelp() {
        this.helpView.show();
    }

}
