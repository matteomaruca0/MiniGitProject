package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;

import java.util.List;

public interface BranchBusinessInterface {

    List<String> listBranches();

    List<String> addedFiles();

    List<String> modifiedFiles();

    List<String> deletedFiles();

    String checkout(String branchName);

    String newBranch(String branchName);

    String deleteBranch(String branchName);

    String mergeBranch(String branchName);

    void commit(String message, List<String> fileNames);
}
