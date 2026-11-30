package ch.supsi.minigit.frontend.event;

import ch.supsi.minigit.frontend.event.snapshot.FileContentState;

public class FileContentChangeEvent extends AbstractEvent{
    private final FileContentState fileContentState;

    public FileContentChangeEvent(FileContentState fileContentState) {
        this.fileContentState = fileContentState;
    }

    public FileContentState getFileContentState() {
        return fileContentState;
    }
}
