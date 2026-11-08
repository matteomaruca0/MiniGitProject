package ch.supsi.minigit.frontend.model;

public interface BranchEventHandler {
    void checkoutBranch(String branchName);
    void checkoutNewBranch(String branchName);
}
