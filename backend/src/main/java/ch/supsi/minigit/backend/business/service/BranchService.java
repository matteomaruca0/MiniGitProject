package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.BranchBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.dto.BranchStatusDTO;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.BranchAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.BranchNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.MergeIntoItselfException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.exceptions.NothingToCommitException;
import ch.supsi.minigit.backend.business.exceptions.UncommittedChangesException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BranchService implements BranchBusinessInterface {

    private static BranchService myself;
    private final RepositoryBusinessInterface repositoryModel;

    protected BranchService(RepositoryBusinessInterface repositoryModel) {
        this.repositoryModel = repositoryModel;
    }

    private BranchService() {
        this(RepositoryModel.getInstance());
    }

    public static BranchService getInstance() {
        if (myself == null) {
            myself = new BranchService();
        }
        return myself;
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

    @Override
    public BranchStatusDTO branchStatus() {
        Repository repository = this.repositoryModel.getCurrentRepository();
        if (repository == null || repository.getCurrentBranch() == null) {
            throw new NoRepositoryOpenException();
        }

        Branch currentBranch = repository.getCurrentBranch();

        List<String> addedFiles = new ArrayList<>();
        List<String> modifiedFiles = new ArrayList<>();

        // Scansiono dei file presenti nel branch
        for (File file : currentBranch.getFiles()) {
            if (file.getCommittedContent() == null) { //qui si controlla se la repository abbia quel file già (quindi si loada dalla persistenza la repo e si vede se ha quel file)
                addedFiles.add(file.getNameFile());
            } else if (!file.getContentFile().equals(file.getCommittedContent())) {
                modifiedFiles.add(file.getNameFile());
            }
        }

        // Scansiono i file eliminati nel branch
        List<String> deletedFiles = new ArrayList<>(currentBranch.getDeletedFiles());

        // Creo il DTO
        return new BranchStatusDTO(
                addedFiles.stream().sorted().toList(),
                modifiedFiles.stream().sorted().toList(),
                deletedFiles.stream().sorted().toList()
        );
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
        BranchStatusDTO branchStatusDTO = this.branchStatus();

        return !(branchStatusDTO.addedFiles().isEmpty() && branchStatusDTO.deletedFiles().isEmpty() && branchStatusDTO.modifiedFiles().isEmpty());
    }
}
