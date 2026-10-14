package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.BranchControllerInterface;

public class BranchController implements BranchControllerInterface {
    private static BranchController myself;

    protected BranchController(){}

    public static BranchController getInstance(){
        if (myself == null)
            myself = new BranchController();
        return myself;
    }
}
