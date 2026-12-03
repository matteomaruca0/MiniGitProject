package ch.supsi.minigit.frontend.controller;

import java.util.List;

//TODO delete we dont use
public interface ApplicationEventController extends EventController {
    void save();

    void saveFileContent(String filePath, String content);

}
