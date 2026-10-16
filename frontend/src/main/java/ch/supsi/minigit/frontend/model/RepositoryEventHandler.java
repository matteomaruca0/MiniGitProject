package ch.supsi.minigit.frontend.model;

import java.util.Optional;

public interface RepositoryEventHandler {
    void createNewRepository(String nameRepository);
    void saveRepository();
    // the name of the open repository, empty if none is open (Q&A 7: the clients start without one)
    Optional<String> getCurrentRepositoryName();

    // the name of the current branch of the open repository, empty if none is open
    Optional<String> getCurrentBranchName();

}
