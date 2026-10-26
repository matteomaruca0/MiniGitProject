package ch.supsi.minigit.backend.business.dto;

// Usiamo come classe quando salvi content di un file, se un giorno vuoi passare altro ti basta modificare questo

public record SaveFileRequest(String name, String content) {
}
