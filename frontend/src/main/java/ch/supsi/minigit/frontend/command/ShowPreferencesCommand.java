package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.PreferencesEventController;

public class ShowPreferencesCommand implements Command {

    final private PreferencesEventController receiver;

    public ShowPreferencesCommand(PreferencesEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showPreferences();
    }

}
