package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;
import java.util.Optional;

public interface RepositoryControllerInterface {
    // the translated feedback for the user: the repository has been created, or the message of the error
    String newRepository();
    // the translated feedback for the user: the repository has been saved, or the message of the error
    String saveRepository();
    String saveRepositoryAs(String repositoryName);
    String loadRepository(String repositoryInfo);
    List<String> listRepositories();
    boolean isOpenRepo();
    Optional<String> getCurrentRepositoryName();
    Optional<String> getCurrentBranchName();
    // true if the open repository has changes that are not saved yet, false without one
    boolean hasUnsavedChanges();
}
