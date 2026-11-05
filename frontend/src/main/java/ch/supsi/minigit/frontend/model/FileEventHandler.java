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

    // "Edit file" (user stories 10 and 11): the selected file goes in edit mode, its content becomes editable in the text editor
    void editFile();

    // the file in edit mode, empty if none is edited: selecting another file exits the edit mode
    Optional<String> getEditedFile();

    // the content of the file in edit mode, as typed in the text editor: pending until it is saved
    Optional<String> getEditedContent();

    // the content typed in the text editor for the file in edit mode
    void changeEditedContent(String content);

    // whether the content of the file in edit mode is not its last saved one: the file manager and the current file
    // show it with an asterisk (*) (user story 13), and the edits are saved or discarded before switching file or repository
    // and before quitting, so that no two files have unsaved edits (Q&A: changes to a file cannot be left unsaved)
    boolean hasUnsavedEdits();

    // "Save file": the pending content is saved into the repository state, then the file exits the edit mode;
    // the feedback goes to the feedback area
    void saveFile();

    // "Delete file" (user story 12): the selected file is removed from the current branch, also if it is in edit mode
    // (its pending content is lost); no file is selected anymore and the feedback goes to the feedback area
    void deleteFile();

    // "Reset file": the pending content is discarded, the file goes back to its last saved content (not the last committed one)
    // and exits the edit mode; the feedback goes to the feedback area
    void resetFile();

}
