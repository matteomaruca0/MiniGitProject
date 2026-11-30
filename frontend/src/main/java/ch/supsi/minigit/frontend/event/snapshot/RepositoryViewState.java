package ch.supsi.minigit.frontend.event.snapshot;

public record RepositoryViewState (
        RepositoryInfoState repositoryInfoState,
        FileManagerState fileManagerState,
        FileContentState fileContentState) {
}
