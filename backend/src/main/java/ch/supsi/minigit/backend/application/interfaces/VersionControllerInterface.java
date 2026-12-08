package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.AboutInfoDTO;

public interface VersionControllerInterface {

    // the name of the application, the version and the build date of the backend and the developers, in one DTO
    AboutInfoDTO getAboutInfo();
}
