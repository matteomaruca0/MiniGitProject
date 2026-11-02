package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public interface FileEventController extends EventController {

    // the views updated after a file is selected
    void initialize(List<DataView> views);

    // the file selected in the file manager, null if none is selected
    void selectFile(String fileName);

}
