package ch.supsi.minigit.backend.application.dto;

import java.time.Instant;
import java.util.List;

public record AboutInfoDTO(String applicationName, String backendVersion, Instant backendBuildDate,
                           List<String> developers) {
}
