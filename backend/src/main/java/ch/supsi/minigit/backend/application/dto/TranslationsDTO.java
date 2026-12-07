package ch.supsi.minigit.backend.application.dto;

import java.util.Map;

public record TranslationsDTO(String language, Map<String, String> messages) {
    public TranslationsDTO { messages = Map.copyOf(messages); }
}
