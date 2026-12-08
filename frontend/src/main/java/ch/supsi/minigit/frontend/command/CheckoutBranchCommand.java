package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.BranchEventController;

public class CheckoutBranchCommand implements Command{

    private final BranchEventController receiver;

    private String branchName;

    public CheckoutBranchCommand(BranchEventController receiver) {
        this.receiver = receiver;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    @Override
    public void execute() {
        receiver.checkoutBranch(this.branchName);
    }
}
