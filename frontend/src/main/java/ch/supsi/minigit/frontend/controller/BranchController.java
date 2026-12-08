package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.BranchEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.List;

public class BranchController implements BranchEventController{

    private BranchEventHandler branchModel;

    private DialogView newBranchView;

    @Inject
    protected BranchController(BranchEventHandler branchModel) {
        this.branchModel = branchModel;
    }

    @Override
    public void initialize(DialogView newBranchView) {
        this.newBranchView = newBranchView;
    }

    @Override
    public void checkoutBranch(String branchName) {
        this.branchModel.checkoutBranch(branchName);
    }

    @Override
    public void checkoutNewBranch(String branchName) {
        branchModel.checkoutNewBranch(branchName);

        this.newBranchView.close();
    }

    @Override
    public void showNewBranchDialog() {
        this.newBranchView.show();
    }
}
