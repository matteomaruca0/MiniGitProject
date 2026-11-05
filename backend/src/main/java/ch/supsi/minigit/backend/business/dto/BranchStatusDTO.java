package ch.supsi.minigit.backend.business.dto;


import java.util.List;

// Record per tornare cosa è stato aggiunto, rimosso o modificato nel branch
public record BranchStatusDTO(List<String> addedFiles, List<String> modifiedFiles, List<String> deletedFiles) {
}
