package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;
import java.util.Optional;

// Keep Repo data: its persistence is in RepositoryService
public class RepositoryModel implements RepositoryBusinessInterface {

    private static RepositoryModel myself;

    private Repository currentRepository;

    protected RepositoryModel() {
    }

    public static RepositoryModel getInstance(){
        if (myself == null)
            myself = new RepositoryModel();
        return myself;
    }

    @Override
    public void setCurrentRepository(Repository currentRepository) {
        this.currentRepository = currentRepository;
    }

    @Override
    public Repository getCurrentRepository() {
        return currentRepository;
    }

    @Override
    public boolean newRepository() {
        if (this.currentRepository != null) {
            return false;
        } else {
            this.currentRepository = new Repository(null);
            // a new repository is not saved (user story 1): quitting without saving it loses it
            this.currentRepository.markUnsavedChanges();
            return true;
        }
    }

    //Getter of the repository
    @Override
    public Optional<String> getCurrentRepositoryName() {
        return Optional.ofNullable(this.currentRepository).map(Repository::getNameRepo);
    }

    @Override
    public Optional<String> getCurrentBranchName() {
        return Optional.ofNullable(this.currentRepository)
                .map(Repository::getCurrentBranch)
                .map(Branch::getNameBranch);
    }

    @Override
    public List<String> getCurrentBranchFileNames() {
        return Optional.ofNullable(this.currentRepository)
                .map(Repository::getCurrentBranch)
                .map(branch -> branch.getFiles().stream()
                        .map(File::getNameFile)
                        .sorted()
                        .toList())
                .orElse(List.of());
    }

    @Override
    public boolean hasUnsavedChanges() {
        return this.currentRepository != null && this.currentRepository.hasUnsavedChanges();
    }
}
