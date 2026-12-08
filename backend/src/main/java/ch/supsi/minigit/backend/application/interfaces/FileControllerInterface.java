package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FileContentDTO;

import java.util.Optional;

public interface FileControllerInterface {
    FeedbackDTO addFiles(String... names);
    FeedbackDTO removeFiles(String... names);
    Optional<String> readContent(String name);
    void changeFileContent(FileContentDTO fileContentDTO);
    FeedbackDTO saveFile(FileContentDTO fileContentDTO);
    FeedbackDTO resetFile(String name);
}
