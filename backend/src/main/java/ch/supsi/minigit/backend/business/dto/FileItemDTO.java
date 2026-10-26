package ch.supsi.minigit.backend.business.dto;

import java.time.LocalDateTime;


// Usiamo per file restituito dal backend - es: lista tutti i file
// TODO vedere se ha senso boolean modified tanto possiamo modificare solo un file alla volta
public record FileItemDTO(String name, boolean modified, LocalDateTime lastModified) {
}
