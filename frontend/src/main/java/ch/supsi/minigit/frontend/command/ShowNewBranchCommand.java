package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.BranchEventController;

public class ShowNewBranchCommand implements Command{

    private final BranchEventController receiver;

    public ShowNewBranchCommand(BranchEventController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute() {
        receiver.showNewBranchDialog();
    }
}
