package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;
import java.util.Optional;

public interface RepositoryBusinessInterface {

    void setCurrentRepository(Repository currentRepository);
    Repository getCurrentRepository();
    boolean newRepository();

    Optional<String> getCurrentRepositoryName();

    Optional<String> getCurrentBranchName();

    List<String> getCurrentBranchFileNames();

    boolean hasUnsavedChanges();
}
