package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.BranchEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogFxView;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.List;

public class BranchController implements BranchEventController{

    private BranchEventHandler branchModel;

    private DialogView newBranchView;

    List<DataView> views;

    @Inject
    protected BranchController(BranchEventHandler branchModel) {
        this.branchModel = branchModel;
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
