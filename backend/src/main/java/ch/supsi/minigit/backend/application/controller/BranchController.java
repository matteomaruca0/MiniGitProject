package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.BranchControllerInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.service.BranchService;

import java.util.List;

public class BranchController implements BranchControllerInterface {
    private static BranchController myself;
    private final BranchBusinessInterface branchService;

    protected BranchController(BranchBusinessInterface branchService) {
        this.branchService = branchService;
    }

    protected BranchController() {
        this(BranchService.getInstance());
    }

    public static BranchController getInstance() {
        if (myself == null)
            myself = new BranchController();
        return myself;
    }

    @Override
    public List<String> checkoutNewBranch(String branchName) {
        return List.of(this.branchService.newBranch(branchName), this.branchService.checkout(branchName));
    }

    @Override
    public String checkoutBranch(String branchName) {
        return this.branchService.checkout(branchName);
    }

    @Override
    public List<String> listBranches() {
        return this.branchService.listBranches();
    }

    @Override
    public BranchStatusDTO branchStatus() {
        return this.branchService.branchStatus();
    }
}
