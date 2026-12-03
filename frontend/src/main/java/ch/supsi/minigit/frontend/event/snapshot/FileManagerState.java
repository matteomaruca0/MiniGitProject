package ch.supsi.minigit.frontend.event.snapshot;

import java.util.List;
import java.util.Optional;

public record FileManagerState(
        List<String> files,
        Optional<String> selectedFile,
        Optional<String> editedFile,
        boolean hasUnsavedEdits) {

    public FileManagerState {
        files = List.copyOf(files);   // snapshot immutabile, uguaglianza per valore
    }

    public static FileManagerState none() {
        return new FileManagerState(List.of(), Optional.empty(), Optional.empty(), false);
    }
}
