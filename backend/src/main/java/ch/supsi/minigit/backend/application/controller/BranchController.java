package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.BranchControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.exceptions.BranchAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.UncommittedChangesException;
import com.google.inject.Inject;

import java.util.List;

public class BranchController implements BranchControllerInterface {
    private final BranchBusinessInterface branchService;
    private final TranslationsBusinessInterface translationModel;

    @Inject
    protected BranchController(BranchBusinessInterface branchService, TranslationsBusinessInterface translationModel) {
        this.branchService = branchService;
        this.translationModel = translationModel;
    }

    @Override
    public List<String> checkoutNewBranch(String branchName) {
        try {
           return List.of(translationModel.translate(this.branchService.newBranch(branchName)) + " " + branchName, translationModel.translate(this.branchService.checkout(branchName)) + " " + branchName);
        } catch (NoRepositoryOpenException | UncommittedChangesException | BranchAlreadyExistsException | BranchNotFoundException | InvalidNameException e) {
            return List.of(translationModel.translate(e));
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
