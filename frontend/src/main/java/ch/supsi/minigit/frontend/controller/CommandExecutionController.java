package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import com.google.inject.Inject;

import java.util.List;

public class CommandExecutionController implements CommandEventController {

    private final CommandEventHandler commandModel;

    private List<DataView> views;

    @Inject
    protected CommandExecutionController(CommandEventHandler commandModel) {
        this.commandModel = commandModel;
    }

    @Override
    public void initialize(List<DataView> views) {
        this.views = views;
    }

    @Override
    public void executeCommand(String command) {
        // do whatever you must do to execute a command
        this.commandModel.executeCommand(command);

        // then update your views
        this.views.forEach(DataView::update);
    }

    @Override
    public void executeCliCommand(String command) {
        this.commandModel.executeCliCommand(command);

        this.views.forEach(DataView::update);
    }

}
