package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import com.google.inject.Inject;

import java.util.List;

//TODO delete we dont use
public class ApplicationController implements ApplicationEventController {

    private final ApplicationEventHandler applicationModel;

    @Inject
    protected ApplicationController(ApplicationEventHandler applicationModel) {
        this.applicationModel = applicationModel;
    }

    @Override
    public void save() {}

    @Override
    public void saveFileContent(String filePath, String content) {}

}

