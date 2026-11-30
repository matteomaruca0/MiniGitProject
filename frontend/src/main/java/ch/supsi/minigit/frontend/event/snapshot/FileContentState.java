package ch.supsi.minigit.frontend.event.snapshot;

import java.util.Optional;

public record FileContentState(
        Optional<String> shownFile,
        String content,
        boolean editable) {

    public static FileContentState none() {
        return new FileContentState(Optional.empty(), "", false);
    }
}
