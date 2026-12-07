package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;

import java.util.List;

public interface BranchControllerInterface {

    List<String> listBranches();

    FeedbackDTO checkoutNewBranch(String branchName);

    FeedbackDTO checkoutBranch(String branchName);
}
