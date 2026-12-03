package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;

public class FileEditStateChangeEvent extends FileManagerEvent{
    public FileEditStateChangeEvent(FileManagerState state) {
        super(state);
    }
}
