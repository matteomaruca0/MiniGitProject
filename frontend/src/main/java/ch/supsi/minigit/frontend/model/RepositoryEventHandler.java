package ch.supsi.minigit.frontend.model;

import java.util.List;
import java.util.Optional;

public interface RepositoryEventHandler {
    void newRepository();
    void saveRepository();
    // overwrite: the user has confirmed to replace the repository already saved there
    void saveRepositoryAs(String repositoryInfo, boolean overwrite);
    void openRepository(String repositoryInfo);

    boolean isOpenRepo();

    // true if the open repository has been opened or saved: otherwise "save" behaves as "save as"
    boolean isRepositorySaved();

    // true if a repository is already saved there: "save as" asks the user to overwrite it
    boolean repositoryExists(String repositoryInfo);

    // the saved repositories for the chooser (Q&A 8), none with the file system
    List<String> listSavedRepositories();

    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();

    // true if the open repository has changes that are not saved yet: quitting asks the user first
    boolean hasUnsavedChanges();

}
