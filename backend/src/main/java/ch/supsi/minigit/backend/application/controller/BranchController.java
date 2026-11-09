package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.BranchControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.exceptions.BranchAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.UncommittedChangesException;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;
import ch.supsi.minigit.backend.business.model.TranslationsModel;
import ch.supsi.minigit.backend.business.service.BranchService;

import java.util.List;

public class BranchController implements BranchControllerInterface {
    private static BranchController myself;
    private final BranchBusinessInterface branchService;
    private final TranslationsBusinessInterface translationModel;

    protected BranchController(BranchBusinessInterface branchService, TranslationsBusinessInterface translationModel) {
        this.branchService = branchService;
        this.translationModel = translationModel;
    }

    protected BranchController() {
        this(BranchService.getInstance(), TranslationsModel.getInstance());
    }

    public static BranchController getInstance() {
        if (myself == null)
            myself = new BranchController();
        return myself;
    }

    @Override
    public String checkoutNewBranch(String branchName) {
        StringBuilder sb = new StringBuilder();

        try {
            sb.append(translationModel.translate(this.branchService.newBranch(branchName)) + " " + branchName + "\n");
            sb.append(translationModel.translate(this.branchService.checkout(branchName)) + " " + branchName + "\n");
            return sb.toString();
        } catch (NoRepositoryOpenException | UncommittedChangesException | BranchAlreadyExistsException | BranchNotFoundException e) {
            return translationModel.translate(e);
        }
    }

    @Override
    public String checkoutBranch(String branchName) {
        try {
            return translationModel.translate(this.branchService.checkout(branchName));
        } catch (NoRepositoryOpenException | BranchNotFoundException | UncommittedChangesException e) {
        return translationModel.translate(e);
    }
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
