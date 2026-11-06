package ch.supsi.minigit.backend.business.dto;

import java.time.LocalDateTime;


// Usiamo per file restituito dal backend - es: lista tutti i file
// unsaved: the file has pending edits (e.g. typed in the text editor of the GUI) that are neither saved nor reset;
// lastCommit: the date of the last commit of the file, null if it was never committed
public record FileItemDTO(String name, boolean unsaved, LocalDateTime lastCommit) {
}
