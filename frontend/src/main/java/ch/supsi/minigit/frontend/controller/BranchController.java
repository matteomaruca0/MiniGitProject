package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.BranchEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogFxView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public class BranchController implements BranchEventController{

    private static BranchController myself;

    private BranchEventHandler branchModel;

    private DialogView newBranchView;

    List<DataView> views;

    protected BranchController() {
        this.branchModel = MiniGitModel.getInstance();
    }

    public static BranchController getInstance(){
        if (myself == null)
            myself = new BranchController();

        return myself;
    }

    @Override
    public void initialize(DialogView newBranchView, List<DataView> views) {
        this.newBranchView = newBranchView;
        this.views = views;
    }

    @Override
    public void checkoutBranch(String branchName) {
        this.branchModel.checkoutBranch(branchName);

        this.views.forEach(DataView::update);
    }

    @Override
    public void checkoutNewBranch(String branchName) {
        branchModel.checkoutNewBranch(branchName);

        this.newBranchView.close();

        this.views.forEach(DataView::update);
    }

    @Override
    public void showNewBranchDialog() {
        this.newBranchView.update();
        this.newBranchView.show();
    }
}
