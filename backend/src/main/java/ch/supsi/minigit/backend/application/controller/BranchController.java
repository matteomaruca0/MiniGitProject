package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.BranchControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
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
    public FeedbackDTO checkoutNewBranch(String branchName) {
        try {
           return new FeedbackDTO(
                   List.of(translationModel.translate(this.branchService.newBranch(branchName)) + " " + branchName, translationModel.translate(this.branchService.checkout(branchName)) + " " + branchName),
                   FeedbackType.INFO);
        } catch (NoRepositoryOpenException | UncommittedChangesException | BranchAlreadyExistsException | BranchNotFoundException | InvalidNameException e) {
            return new FeedbackDTO(
                    List.of(translationModel.translate(e)),
                    FeedbackType.ERROR);
        }
    }

    @Override
    public FeedbackDTO checkoutBranch(String branchName) {
        try {
            return new FeedbackDTO(
                    List.of(translationModel.translate(this.branchService.checkout(branchName))),
                    FeedbackType.INFO);
        } catch (NoRepositoryOpenException | BranchNotFoundException | UncommittedChangesException e) {
            return new FeedbackDTO(
                    List.of(translationModel.translate(e)),
                    FeedbackType.ERROR);
        }
    }

    //TODO vedere se toglierlo non viene usato perche vengono showati dalla CommandLine (comandi VCS)
    @Override
    public List<String> listBranches() {
        return this.branchService.listBranches();
    }
}
