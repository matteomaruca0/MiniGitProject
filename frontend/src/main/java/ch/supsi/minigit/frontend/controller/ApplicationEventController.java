package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

//TODO delete we dont use
public interface ApplicationEventController extends EventController {

    // the views updated after every action
    void initialize(List<DataView> views);

    void save();

    void saveFileContent(String filePath, String content);

}
