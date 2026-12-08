package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FileContentDTO;

import java.util.Optional;

public interface FileControllerInterface {
    // new empty files in the current branch, with the translated feedback for the user: created, or the message of the error
    FeedbackDTO addFiles(String... names);
    // files removed from the current branch, with the translated feedback for the user: deleted, or the message of the error
    FeedbackDTO removeFiles(String... names);
    Optional<String> readContent(String name);
    // the pending edits of the file, which is unsaved until it is saved or reset
    void changeFileContent(FileContentDTO fileContentDTO);
    // the content of the file saved in the repository state, with the translated feedback for the user: saved, or the message of the error
    FeedbackDTO saveFile(FileContentDTO fileContentDTO);
    // the file back to its last saved content, with the translated feedback for the user: reset, or the message of the error
    FeedbackDTO resetFile(String name);
}
