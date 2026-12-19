package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.application.dto.*;

import java.util.List;
import java.util.Optional;

public interface MiniGitControllerFacadeInterface {

    PreferencesDTO getPreferences();

    FeedbackDTO savePreferences(String language, String persistence);

    FeedbackDTO getErrorsLoadingPreferences();

    String translate(String key, Object... arguments);

    TranslationsDTO getTranslations();

    FeedbackDTO newRepository();

    FeedbackDTO saveRepository();

    FeedbackDTO saveRepositoryAs(String repositoryInfo, boolean overwrite);

    boolean isOpenRepo();

    FeedbackDTO loadRepository(String repositoryInfo);

    boolean isRepositorySaved();

    boolean repositoryExists(String repositoryInfo);

    List<String> listSavedRepositories();

    FeedbackDTO executeCommand(String commandLine);

    List<String> getHelp();

    Optional<String> getCurrentRepositoryName();

    Optional<String> getCurrentBranchName();

    List<String> getCurrentBranchFileNames();

    boolean hasUnsavedChanges();

    FeedbackDTO checkoutNewBranch(String branchName);

    List<String> listBranches();

    FeedbackDTO addFiles(String... names);

    FeedbackDTO removeFiles(String... names);

    Optional<String> readContent(String name);

    void changeFileContent(FileContentDTO fileContentDTO);

    FeedbackDTO saveFile(FileContentDTO fileContentDTO);

    FeedbackDTO resetFile(String name);

    AboutInfoDTO getAboutInfo();

    FeedbackDTO checkoutBranch(String branchName);
}
