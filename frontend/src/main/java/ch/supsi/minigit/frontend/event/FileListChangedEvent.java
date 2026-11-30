package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;

public class FileListChangedEvent extends FileManagerEvent{
    public FileListChangedEvent(FileManagerState state) {
        super(state);
    }
}
