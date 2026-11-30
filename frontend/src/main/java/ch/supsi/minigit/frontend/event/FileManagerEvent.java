package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;

public abstract class FileManagerEvent extends AbstractEvent {
    private final FileManagerState state;

    public FileManagerEvent(FileManagerState state) {
        this.state = state;
    }

    public FileManagerState getState() { return state; }
}
