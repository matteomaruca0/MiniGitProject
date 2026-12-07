package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;

import java.util.List;
import java.util.Optional;

public interface RepositoryControllerInterface {
    // the translated feedback for the user: the repository has been created, or the message of the error
    FeedbackDTO newRepository();
    // the translated feedback for the user: the repository has been saved, or the message of the error
    FeedbackDTO saveRepository();
    // the translated feedback for the user: the repository has been saved, or the message of the error
    // (e.g. a repository already saved with that name, if overwrite is false)
    FeedbackDTO saveRepositoryAs(String repositoryInfo, boolean overwrite);
    // the translated feedback for the user: the repository has been opened, or the message of the error
    FeedbackDTO loadRepository(String repositoryInfo);
    boolean isOpenRepo();
    // true if the open repository has been opened or saved: otherwise "save" behaves as "save as"
    boolean isRepositorySaved();
    // true if a repository is already saved there: "save as" asks the user to overwrite it
    boolean repositoryExists(String repositoryInfo);
    // the saved repositories for the chooser (Q&A 8), none with the file system
    List<String> listSavedRepositories();
    Optional<String> getCurrentRepositoryName();
    Optional<String> getCurrentBranchName();
    // the names of the files of the current branch, none without an open repository
    List<String> getCurrentBranchFileNames();
    // true if the open repository has changes that are not saved yet, false without one
    boolean hasUnsavedChanges();
}
