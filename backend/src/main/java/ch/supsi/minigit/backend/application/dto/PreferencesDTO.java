package ch.supsi.minigit.backend.application.dto;

import java.util.List;

public record PreferencesDTO(String language, String persistence,
                             List<String> supportedLanguages, List<String> supportedPersistences) {
}
