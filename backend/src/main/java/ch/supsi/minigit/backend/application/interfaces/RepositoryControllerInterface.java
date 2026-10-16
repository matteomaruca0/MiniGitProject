package ch.supsi.minigit.backend.application.interfaces;

import java.util.Optional;

public interface RepositoryControllerInterface {
    void newRepository(String nameRepo);
    void saveRepository();
    Optional<String> getCurrentRepositoryName();
    Optional<String> getCurrentBranchName();
}
