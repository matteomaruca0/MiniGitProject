package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.VersionBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.VersionControllerInterface;
import ch.supsi.minigit.backend.business.model.VersionModel;

import java.time.Instant;
import java.util.List;

public class VersionController implements VersionControllerInterface {

    private static VersionController myself;

    private final VersionBusinessInterface versionModel;

    protected VersionController(VersionBusinessInterface versionModel) {
        this.versionModel = versionModel;
    }

    public static VersionController getInstance() {
        if (myself == null) {
            myself = new VersionController(VersionModel.getInstance());
        }

        return myself;
    }

    @Override
    public String getApplicationName() {
        return this.versionModel.getApplicationName();
    }

    @Override
    public String getVersion() {
        return this.versionModel.getVersion();
    }

    @Override
    public Instant getBuildDate() {
        return this.versionModel.getBuildDate();
    }

    @Override
    public List<String> getDevelopers() {
        return this.versionModel.getDevelopers();
    }
}
