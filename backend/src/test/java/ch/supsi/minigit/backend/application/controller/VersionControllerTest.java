package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.AboutInfoDTO;
import ch.supsi.minigit.backend.application.interfaces.VersionBusinessInterface;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VersionControllerTest {

    @Test
    void theInformationOfTheAboutIsOneDto() {
        Instant buildDate = Instant.parse("2026-10-27T08:00:00Z");
        VersionBusinessInterface versionModel = mock(VersionBusinessInterface.class);
        when(versionModel.getApplicationName()).thenReturn("MiniGit");
        when(versionModel.getVersion()).thenReturn("1.0");
        when(versionModel.getBuildDate()).thenReturn(buildDate);
        when(versionModel.getDevelopers()).thenReturn(List.of("Ada", "Linus"));

        assertEquals(
                new AboutInfoDTO("MiniGit", "1.0", buildDate, List.of("Ada", "Linus")),
                new VersionController(versionModel).getAboutInfo()
        );
    }
}
