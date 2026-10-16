package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.Optional;

public interface RepositoryBusinessInterface {

    void setCurrentRepository(Repository currentRepository);
    Repository getCurrentRepository();
    void newRepository(String nameRepository);
    void saveRepository();

    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();
}
