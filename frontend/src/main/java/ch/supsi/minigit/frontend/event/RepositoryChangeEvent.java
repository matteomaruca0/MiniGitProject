package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.RepositoryInfoState;
import ch.supsi.minigit.frontend.event.snapshot.RepositoryViewState;

public class RepositoryChangeEvent extends AbstractEvent{
    private final RepositoryInfoState repositoryInfoState;

    public RepositoryChangeEvent(RepositoryInfoState repositoryInfoState) {
        this.repositoryInfoState = repositoryInfoState;
    }

    public RepositoryInfoState getRepositoryInfoState() {
        return repositoryInfoState;
    }
}
