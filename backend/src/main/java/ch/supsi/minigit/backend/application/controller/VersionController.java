package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.VersionBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.VersionControllerInterface;
import com.google.inject.Inject;

import java.time.Instant;
import java.util.List;

public class VersionController implements VersionControllerInterface {

    private final VersionBusinessInterface versionModel;

    @Inject
    protected VersionController(VersionBusinessInterface versionModel) {
        this.versionModel = versionModel;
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
