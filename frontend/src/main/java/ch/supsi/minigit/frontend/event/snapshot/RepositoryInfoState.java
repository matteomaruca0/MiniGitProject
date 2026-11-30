package ch.supsi.minigit.frontend.event.snapshot;

import java.util.Optional;

public record RepositoryInfoState(
        boolean open,
        Optional<String> name,
        Optional<String> currentBranch){

    public static RepositoryInfoState none() {
        return new RepositoryInfoState(false, Optional.empty(), Optional.empty());
    }

}
