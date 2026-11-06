package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;

import java.util.List;

public interface BranchBusinessInterface {

    List<String> listBranches();

    BranchStatusDTO branchStatus();
}

