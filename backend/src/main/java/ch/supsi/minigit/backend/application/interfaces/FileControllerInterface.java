package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;

import java.util.List;

public interface FileControllerInterface {
    void addFiles(String... names);
    void removeFiles(String... names);
    List<FileItemDTO> listFiles(String... names);
    String readContent(String name);
    boolean saveFileContent(SaveFileRequest request);
    void resetFileContent(String name);
}
