package ch.supsi.minigit.backend.business.dto;

import java.time.LocalDateTime;

public record FileItemDTO(String name, boolean modified, LocalDateTime lastModified) {
}
