package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;

public class FileEditStateChangedEvent extends FileManagerEvent{
    public FileEditStateChangedEvent(FileManagerState state) {
        super(state);
    }
}
