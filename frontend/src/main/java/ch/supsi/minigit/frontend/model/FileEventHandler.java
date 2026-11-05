package ch.supsi.minigit.frontend.model;

import java.util.List;
import java.util.Optional;

// the files of the current branch, as the file manager shows them
public interface FileEventHandler extends EventHandler {

    // the names of the files of the current branch, as the backend has them now: none if no repository is open
    List<String> getCurrentBranchFiles();

    // the file selected in the file manager, on which the file actions work (edit, save, reset, delete): null for none
    void selectFile(String fileName);

    // the selected file, empty if none is selected or if it is not in the current branch anymore (e.g. after rm)
    Optional<String> getSelectedFile();

    // the last saved content of the selected file, shown by the text editor (user story 18): empty if none is selected
    Optional<String> getSelectedFileContent();

    // a new empty file in the current branch, selected once created (user story 9): the feedback goes to the feedback area
    void createFile(String fileName);

}
