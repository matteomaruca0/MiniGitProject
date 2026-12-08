package ch.supsi.minigit.frontend.model;

import java.util.List;
import java.util.Optional;

public interface FileEventHandler extends EventHandler {

    List<String> getCurrentBranchFiles();

    void selectFile(String fileName);

    Optional<String> getSelectedFile();

    Optional<String> getSelectedFileContent();

    void createFile(String fileName);

    void editFile();

    Optional<String> getEditedFile();

    Optional<String> getEditedContent();

    void changeEditedContent(String content);

    boolean hasUnsavedEdits();

    void saveFile();

    void deleteFile();

    void resetFile();

}
