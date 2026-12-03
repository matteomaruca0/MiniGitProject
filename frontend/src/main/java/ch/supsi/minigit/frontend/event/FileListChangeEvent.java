package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;

public class FileListChangeEvent extends FileManagerEvent{
    public FileListChangeEvent(FileManagerState state) {
        super(state);
    }
}
