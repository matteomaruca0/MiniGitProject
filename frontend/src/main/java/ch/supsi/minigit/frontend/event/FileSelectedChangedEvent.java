package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;

public class FileSelectedChangedEvent extends FileManagerEvent{
    public FileSelectedChangedEvent(FileManagerState state) {
        super(state);
    }
}
