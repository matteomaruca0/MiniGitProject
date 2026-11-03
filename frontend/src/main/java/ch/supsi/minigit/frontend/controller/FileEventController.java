package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public interface FileEventController extends EventController {

    // the view that asks the name of the new file
    // and the views updated after a file is selected or created
    void initialize(DialogView newFileView, List<DataView> views);

    // the file selected in the file manager, null if none is selected
    void selectFile(String fileName);

    // "New file..." asks the name of the file immediately (user story 9)
    void showNewFileDialog();

    // the new empty file, with the name given in the new file dialog
    void createFile(String fileName);

}
