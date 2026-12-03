package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.RepositoryInfoState;

public class RepositoryChangeEvent extends AbstractEvent{
    private final RepositoryInfoState repositoryInfoState;

    public RepositoryChangeEvent(RepositoryInfoState repositoryInfoState) {
        this.repositoryInfoState = repositoryInfoState;
    }

    public RepositoryInfoState getState() {
        return repositoryInfoState;
    }
}
