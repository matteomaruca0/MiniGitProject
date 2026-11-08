package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;
import java.util.Optional;

public interface RepositoryBusinessInterface {

    void setCurrentRepository(Repository currentRepository);
    Repository getCurrentRepository();
    void commit(String message);
    boolean newRepository();
    boolean saveRepository(String commitMessage);
    boolean saveRepositoryAs(String repositoryName, String commitMessage);
    boolean loadRepository(String repositoryInfo);

    //Getter
    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();

    // the names of the files of the current branch, in alphabetical order: none if no repository is open
    List<String> getCurrentBranchFileNames();

    // true if the open repository has changes that are not saved yet (e.g. a new repository, or a new file), false without one
    boolean hasUnsavedChanges();
}
