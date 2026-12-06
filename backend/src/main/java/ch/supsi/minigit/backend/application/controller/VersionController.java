package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.AboutInfoDTO;
import ch.supsi.minigit.backend.application.interfaces.VersionBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.VersionControllerInterface;
import com.google.inject.Inject;

public class VersionController implements VersionControllerInterface {

    private final VersionBusinessInterface versionModel;

    @Inject
    protected VersionController(VersionBusinessInterface versionModel) {
        this.versionModel = versionModel;
    }

    @Override
    public AboutInfoDTO getAboutInfo() {
        // il business restituisce i singoli valori, il controller li mette in un DTO per il frontend
        return new AboutInfoDTO(
                this.versionModel.getApplicationName(),
                this.versionModel.getVersion(),
                this.versionModel.getBuildDate(),
                this.versionModel.getDevelopers()
        );
    }
}
