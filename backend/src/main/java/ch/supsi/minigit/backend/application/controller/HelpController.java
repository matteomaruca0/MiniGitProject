package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.HelpBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.HelpControllerInterface;
import com.google.inject.Inject;

import java.util.List;

public class HelpController implements HelpControllerInterface {

    private final HelpBusinessInterface helpModel;

    // allows tests to use a mocked model
    @Inject
    protected HelpController(HelpBusinessInterface helpModel) {
        this.helpModel = helpModel;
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
