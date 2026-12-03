package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileManagerState;

public class FileSelectedChangeEvent extends FileManagerEvent{
    public FileSelectedChangeEvent(FileManagerState state) {
        super(state);
    }
}
