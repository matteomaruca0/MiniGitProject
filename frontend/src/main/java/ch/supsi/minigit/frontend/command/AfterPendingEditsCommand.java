package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

// a command executed only once the pending edits of the edited file are saved or discarded (e.g. new repository, quit)
public class AfterPendingEditsCommand implements Command {

    final private FileEventController receiver;

    final private Command command;

    public AfterPendingEditsCommand(FileEventController receiver, Command command) {
        this.receiver = receiver;
        this.command = command;
    }

    @Override
    public void execute() {
        receiver.runAfterPendingEdits(this.command::execute);
    }

}
