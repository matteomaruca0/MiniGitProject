package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DialogView;

public interface FileEventController extends EventController {

    void initialize(DialogView newFileView, DialogView unsavedFileView, DialogView deleteFileView);

    void selectFile(String fileName);

    void showNewFileDialog();

    void createFile(String fileName);

    void editFile();

    void changeEditedContent(String content);

    void saveFile();

    void showDeleteFileDialog();

    void deleteFile();

    void resetFile();

    void runAfterPendingEdits(Runnable action);

    void saveEditsAndContinue();

    void discardEditsAndContinue();

}
