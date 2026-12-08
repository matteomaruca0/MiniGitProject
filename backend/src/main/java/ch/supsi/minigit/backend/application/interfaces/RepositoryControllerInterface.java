package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;

import java.util.List;
import java.util.Optional;

public interface RepositoryControllerInterface {
    FeedbackDTO newRepository();
    FeedbackDTO saveRepository();
    FeedbackDTO saveRepositoryAs(String repositoryInfo, boolean overwrite);
    FeedbackDTO loadRepository(String repositoryInfo);
    boolean isOpenRepo();
    boolean isRepositorySaved();
    boolean repositoryExists(String repositoryInfo);
    List<String> listSavedRepositories();
    Optional<String> getCurrentRepositoryName();
    Optional<String> getCurrentBranchName();
    List<String> getCurrentBranchFileNames();
    boolean hasUnsavedChanges();
}
