package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface BranchControllerInterface {

    List<String> listBranches();

    List<String> checkoutNewBranch(String branchName);

    String checkoutBranch(String branchName);
}
