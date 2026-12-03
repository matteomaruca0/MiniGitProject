package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;

import java.util.List;

//TODO delete we dont use
public class ApplicationController implements ApplicationEventController {

    private static ApplicationController myself;

    private final ApplicationEventHandler applicationModel;

    protected ApplicationController() {
        this.applicationModel = MiniGitModel.getInstance();
    }

    public static ApplicationController getInstance() {
        if (myself == null) {
            myself = new ApplicationController();
        }

        return myself;
    }

    @Override
    public void save() {}

    @Override
    public void saveFileContent(String filePath, String content) {}

}

