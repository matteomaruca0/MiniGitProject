package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.*;
import com.google.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BranchService implements BranchBusinessInterface {

    private final RepositoryBusinessInterface repositoryModel;

    @Inject
    protected BranchService(RepositoryBusinessInterface repositoryModel) {
        this.repositoryModel = repositoryModel;
    }

    @Override
    public List<String> listBranches() {
        Repository repository = this.repositoryModel.getCurrentRepository();
        if (repository == null) {
            throw new NoRepositoryOpenException();
        }

        String currentBranchName = repository.getCurrentBranchName();
        return repository.getBranches().stream()
                .map(Branch::getNameBranch)
                .map(name -> name.equals(currentBranchName) ? "* " + name : name)
                .toList();
    }

    // STATUS (branch -s): the changes of the current branch since its last commit

    @Override
    public List<String> addedFiles() {
        List<String> addedFiles = new ArrayList<>();

        // i file mai committati
        for (File file : this.currentBranch().getFiles()) {
            if (file.getCommittedContent() == null) {
                addedFiles.add(file.getNameFile());
            }
        }

        return addedFiles.stream().sorted().toList();
    }

    @Override
    public List<String> modifiedFiles() {
        List<String> modifiedFiles = new ArrayList<>();

        // i file committati il cui contenuto è cambiato dall'ultimo commit
        for (File file : this.currentBranch().getFiles()) {
            if (file.getCommittedContent() != null && !file.getContentFile().equals(file.getCommittedContent())) {
                modifiedFiles.add(file.getNameFile());
            }
        }

        return modifiedFiles.stream().sorted().toList();
    }

    @Override
    public List<String> deletedFiles() {
        // i file committati ed eliminati dall'ultimo commit
        return this.currentBranch().getDeletedFiles().stream().sorted().toList();
    }

    // il branch corrente del repository aperto
    private Branch currentBranch() {
        Repository repository = this.repositoryModel.getCurrentRepository();
        if (repository == null || repository.getCurrentBranch() == null) {
            throw new NoRepositoryOpenException();
        }

        return repository.getCurrentBranch();
    }

    @Override
    public String checkout(String branchName){
        Repository repository = this.repositoryModel.getCurrentRepository();

        if (repository == null) {
            throw new NoRepositoryOpenException();
        }

        Branch branch = repository.findBranchByName(branchName)
                .orElseThrow(() -> new BranchNotFoundException(branchName));

        if (this.hasPendingModifications()) {
            throw new UncommittedChangesException(List.of(repository.getCurrentBranchName()));
        }

        repository.setCurrentBranch(branch);
        return "branch.checkout";
    }

    //NewBranch
    @Override
    public String newBranch(String branchName) {
        Repository repository = this.repositoryModel.getCurrentRepository();

        if (repository == null) {
            throw new NoRepositoryOpenException();
        }

        if (branchName == null || branchName.isBlank() || branchName.length() > Branch.MAX_NAME_LENGTH) {
            throw new InvalidNameException(branchName);
        }

        if (this.hasPendingModifications()) {
            throw new UncommittedChangesException(List.of(repository.getCurrentBranchName()));
        }

        if (repository.findBranchByName(branchName).orElse(null) != null){
            throw new BranchAlreadyExistsException(branchName);
        }

        Branch currentBranch = repository.getCurrentBranch();

        Branch newBranch = currentBranch.deepCopy(branchName);

        repository.addBranch(newBranch);
        return "branch.new";
    }

    //DeleteBranch
    @Override
    public String deleteBranch(String branchName) {
        Repository repository = this.repositoryModel.getCurrentRepository();

        if (repository == null) {
            throw new NoRepositoryOpenException();
        }

        if (branchName == null || branchName.isBlank() || branchName.length() > Branch.MAX_NAME_LENGTH) {
            throw new InvalidNameException(branchName);
        }

        if (branchName.equals(this.repositoryModel.getCurrentRepository().getCurrentBranchName())) {
            throw new BranchDeleteItselfException(branchName);
        }

        // Se il branch non esiste throw di BranchNotFoundException
        Branch branchToDelete = repository.findBranchByName(branchName).orElseThrow(() -> new BranchNotFoundException(branchName));

        repository.removeBranch(branchToDelete);
        repository.markUnsavedChanges();
        return "branch.delete";
    }

    public String mergeBranch(String branchName){
        Repository repository = repositoryModel.getCurrentRepository();

        if (repository == null) {
            throw new NoRepositoryOpenException();
        }

        if (this.hasPendingModifications()) {
            throw new UncommittedChangesException(List.of(repository.getCurrentBranchName()));
        }

        Branch sourceBranch = repository.findBranchByName(branchName)
                .orElseThrow(() -> new BranchNotFoundException(branchName));

        Branch targetBranch = repository.getCurrentBranch();

        if (sourceBranch == targetBranch) {
            throw new MergeIntoItselfException(branchName);
        }

        targetBranch.mergeFrom(sourceBranch);

        return "branch.merge";
    }

    @Override
    public void commit(String message, List<String> fileNames) {
        Repository repository = this.repositoryModel.getCurrentRepository();
        if (repository == null || repository.getCurrentBranch() == null) {
            throw new NoRepositoryOpenException();
        }

        // Un commit senza file non ha nulla da committare
        if (fileNames == null || fileNames.isEmpty()) {
            throw new NothingToCommitException();
        }

        // Controllo quali file esistono e quali no, se c'è anche solo un file inesistente non faccio il commit
        Branch branch = repository.getCurrentBranch();
        for (String fileName : fileNames) {
            boolean exists = branch.getFiles().stream()
                    .anyMatch(file -> file.getNameFile().equals(fileName));
            if (!exists && !branch.getDeletedFiles().contains(fileName)) {
                throw new FileNotFoundException(fileName);
            }
        }

        // Controllo che tutti i file abbiano modifiche, altrimenti annullo l'intero commit
        boolean allFilesHavePendingChanges = fileNames.stream().allMatch(fileName ->
                // Controllo se il file è stato eliminato o se il contenuto attuale è diverso dal contenuto committato
                branch.getDeletedFiles().contains(fileName)
                        || branch.getFiles().stream()
                        .filter(file -> file.getNameFile().equals(fileName))
                        .anyMatch(file -> file.getCommittedContent() == null
                                || !Objects.equals(file.getContentFile(), file.getCommittedContent())));
        if (!allFilesHavePendingChanges) {
            throw new NothingToCommitException();
        }

        branch.commit(message, fileNames);
        repository.markUnsavedChanges();
    }

    //hasmodifications
    private boolean hasPendingModifications() throws NoRepositoryOpenException {
        return !(this.addedFiles().isEmpty() && this.deletedFiles().isEmpty() && this.modifiedFiles().isEmpty());
    }
}
