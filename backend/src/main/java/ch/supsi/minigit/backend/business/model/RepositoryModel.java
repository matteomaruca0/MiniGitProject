package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;
import java.util.Optional;

public class RepositoryModel implements RepositoryBusinessInterface {

    private Repository currentRepository;

    protected RepositoryModel() {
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
            this.currentRepository.markUnsavedChanges();
            return true;
        }
    }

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
