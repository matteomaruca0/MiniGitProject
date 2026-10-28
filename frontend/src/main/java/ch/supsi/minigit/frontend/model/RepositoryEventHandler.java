package ch.supsi.minigit.frontend.model;

import java.util.List;
import java.util.Optional;

public interface RepositoryEventHandler {
    void newRepository();
    void saveRepository();
    void saveRepositoryAs(String repositoryName);
    void openRepository(String repositoryInfo);

    boolean isOpenRepo();

    List<String> getListRepositories();
    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();

    // true if the open repository has changes that are not saved yet: quitting asks the user first
    boolean hasUnsavedChanges();

}
