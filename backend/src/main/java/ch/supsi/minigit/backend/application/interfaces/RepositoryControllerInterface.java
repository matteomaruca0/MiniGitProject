package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;
import java.util.Optional;

public interface RepositoryControllerInterface {
    // the translated feedback for the user: the repository has been created, or the message of the error
    String newRepository();
    // the translated feedback for the user: the repository has been saved, or the message of the error
    String saveRepository(String commitMessage);
    String saveRepositoryAs(String repositoryName, String commitMessage);
    String loadRepository(String repositoryInfo);
    boolean isOpenRepo();
    Optional<String> getCurrentRepositoryName();
    Optional<String> getCurrentBranchName();
    // the names of the files of the current branch, none without an open repository
    List<String> getCurrentBranchFileNames();
    // true if the open repository has changes that are not saved yet, false without one
    boolean hasUnsavedChanges();
}
