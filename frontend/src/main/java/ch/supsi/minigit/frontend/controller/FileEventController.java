package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface FileEventController extends EventController {

    // the view that asks the name of the new file, the view that asks to save or discard the pending edits,
    // the view that asks to confirm the delete and the views updated after a file is selected, created, edited or deleted
    void initialize(DialogView newFileView, DialogView unsavedFileView, DialogView deleteFileView, List<DataView> views);

    // the file selected in the file manager, null if none is selected:
    // the pending edits of another file are saved or discarded first
    void selectFile(String fileName);

    // "New file..." asks the name of the file immediately (user story 9)
    void showNewFileDialog();

    // the new empty file, with the name given in the new file dialog
    void createFile(String fileName);

    // "Edit file": the selected file goes in edit mode (user stories 10 and 11)
    void editFile();

    // the content typed in the text editor for the file in edit mode
    void changeEditedContent(String content);

    // "Save file": the content of the text editor is saved into the repository state, then the edit mode ends
    void saveFile();

    // "Delete file" asks to confirm the delete of the selected file first (user story 12)
    void showDeleteFileDialog();

    // the delete confirmed in the dialog: the selected file is removed, the editor is cleared if it showed it
    void deleteFile();

    // "Reset file": the pending edits are discarded, the editor shows the last saved content again
    void resetFile();

    // runs the action now, or once the pending edits of the file in edit mode are saved or discarded (Save / Discard),
    // never if the user cancels: switching file or repository, and quitting, leave no pending edits
    void runAfterPendingEdits(Runnable action);

    // the answers of the unsaved edits dialog, which then run the action waiting for them
    void saveEditsAndContinue();

    void discardEditsAndContinue();

}
