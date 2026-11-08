package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.BranchEventController;

public class CheckoutNewBranchCommand implements Command{

    private final BranchEventController receiver;

    private String branchName;

    public CheckoutNewBranchCommand(BranchEventController receiver) {
        this.receiver = receiver;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    @Override
    public void execute() {
        receiver.checkoutNewBranch(branchName);
    }
}
