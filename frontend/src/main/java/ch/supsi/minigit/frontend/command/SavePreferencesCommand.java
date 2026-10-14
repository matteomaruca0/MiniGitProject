package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.PreferencesEventController;

public class SavePreferencesCommand implements Command {

    final private PreferencesEventController receiver;

    private String language;

    private String persistence;

    public SavePreferencesCommand(PreferencesEventController receiver) {
        this.receiver = receiver;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setPersistence(String persistence) {
        this.persistence = persistence;
    }

    @Override
    public void execute() {
        receiver.savePreferences(this.language, this.persistence);
    }

}
