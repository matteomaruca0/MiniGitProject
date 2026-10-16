package ch.supsi.minigit.backend.application.interfaces;

import java.util.Optional;

public interface RepositoryControllerInterface {
    // the translated feedback for the user: the repository has been created, or the message of the error
    String newRepository(String nameRepo);
    // the translated feedback for the user: the repository has been saved, or the message of the error
    String saveRepository();
    boolean isOpenRepo();
    Optional<String> getCurrentRepositoryName();
    Optional<String> getCurrentBranchName();
}
