package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;
import java.util.Optional;

public interface RepositoryBusinessInterface {

    void setCurrentRepository(Repository currentRepository);
    Repository getCurrentRepository();
    boolean newRepository();
    boolean saveRepository();
    boolean saveRepositoryAs(String repositoryName);
    boolean loadRepository(String repositoryInfo);
    List<String> listRepositories();

    //Getter
    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();

    // true if the open repository has changes that are not saved yet (e.g. a new repository, or a new file), false without one
    boolean hasUnsavedChanges();
}
