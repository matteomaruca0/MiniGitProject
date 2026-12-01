package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import com.google.inject.Inject;

import java.util.List;

public class ApplicationController implements ApplicationEventController {

    private final ApplicationEventHandler applicationModel;

    private List<DataView> views;

    @Inject
    protected ApplicationController(ApplicationEventHandler applicationModel) {
        this.applicationModel = applicationModel;
    }

    @Override
    public void initialize(List<DataView> views) {
        this.views = views;
    }

    @Override
    public void save() {
        // todo: do whatever you must do to save the current filesystem

        // then update your views
        this.views.forEach(DataView::update);
    }

    @Override
    public void saveFileContent(String filePath, String content) {
        // todo: do whatever you must do to save the current filesystem

        // then update your views
        this.views.forEach(DataView::update);
    }

}

