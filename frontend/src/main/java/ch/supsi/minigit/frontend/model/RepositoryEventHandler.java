package ch.supsi.minigit.frontend.model;

import java.util.List;
import java.util.Optional;

public interface RepositoryEventHandler {
    void newRepository();
    void saveRepository();
    void saveRepositoryAs(String repositoryInfo, boolean overwrite);
    void openRepository(String repositoryInfo);

    boolean isOpenRepo();

    boolean isRepositorySaved();

    boolean repositoryExists(String repositoryInfo);

    List<String> listSavedRepositories();

    Optional<String> getCurrentRepositoryName();

    Optional<String> getCurrentBranchName();

    boolean hasUnsavedChanges();

}
