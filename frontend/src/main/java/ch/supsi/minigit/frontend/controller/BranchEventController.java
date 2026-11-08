package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface BranchEventController extends EventController {

    void initialize(DialogView newBranchView, List<DataView> views);
    void checkoutBranch(String branchName);
    void checkoutNewBranch(String branchName);
    void showNewBranchDialog();
}
