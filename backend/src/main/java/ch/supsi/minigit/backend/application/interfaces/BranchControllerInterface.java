package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;

import java.util.List;

public interface BranchControllerInterface {

    List<String> listBranches();

    BranchStatusDTO branchStatus();

    List<String> checkoutNewBranch(String branchName);

    String checkoutBranch(String branchName);
}
