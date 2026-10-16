package ch.supsi.minigit.backend.application.interfaces;

import java.util.Optional;

public interface RepositoryControllerInterface {
    boolean newRepository(String nameRepo);
    boolean saveRepository();
    boolean isOpenRepo();
    Optional<String> getCurrentRepositoryName();
    Optional<String> getCurrentBranchName();
}
