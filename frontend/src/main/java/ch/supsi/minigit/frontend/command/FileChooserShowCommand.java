package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;
import ch.supsi.minigit.frontend.controller.RepositoryEventController;

public class FileChooserShowCommand implements Command{

    private final RepositoryEventController receiver;

    public FileChooserShowCommand(RepositoryEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
    }
}
