package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public class CommandExecutionController implements CommandEventController {

    private static CommandExecutionController myself;

    private final CommandEventHandler commandModel;

    private List<DataView> views;

    protected CommandExecutionController() {
        this.commandModel = MiniGitModel.getInstance();
    }

    public static CommandExecutionController getInstance() {
        if (myself == null) {
            myself = new CommandExecutionController();
        }

        return myself;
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

    @Override
    public void showHelp() {
        this.commandModel.showHelp();

        this.views.forEach(DataView::update);
    }

}
