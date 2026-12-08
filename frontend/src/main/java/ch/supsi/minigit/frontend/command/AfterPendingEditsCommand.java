package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;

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
