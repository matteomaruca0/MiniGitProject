package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.HelpBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.HelpControllerInterface;
import ch.supsi.minigit.backend.business.model.HelpModel;

import java.util.List;

public class HelpController implements HelpControllerInterface {

    private static HelpController myself;

    private final HelpBusinessInterface helpModel;

    // allows tests to use a mocked model
    protected HelpController(HelpBusinessInterface helpModel) {
        this.helpModel = helpModel;
    }

    public static HelpController getInstance() {
        if (myself == null) {
            myself = new HelpController(HelpModel.getInstance());
        }

        return myself;
    }

    @Override
    public List<String> getHelp() {
        return this.helpModel.getHelp();
    }

    @Override
    public List<String> getCliMenu() {
        return this.helpModel.getCliMenu();
    }

    @Override
    public List<String> getRepositoryHelp() {
        return this.helpModel.getRepositoryHelp();
    }
}
