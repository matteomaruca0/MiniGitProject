package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

//Chiedere se i metodi vanno lasciati al file anche se in realta li aggiungiamo al branch
public class FileService implements FileBusinessInterface {
    private static FileService myself;
    private final RepositoryBusinessInterface repositoryModel;

    private FileService() {
        this.repositoryModel = RepositoryModel.getInstance();
    }

    public static FileService getInstance() {
        if (myself == null) {
            myself = new FileService();
        }
        return myself;
    }

    @Override
    public void addFiles(String... names) {
        Branch branch = currentBranch();
        for (String name : names) {
            validateName(name);
            File file = findFile(branch, name);
            if (file == null) {
                branch.addFile(new File(name, "", branch));
                branch.getDeletedFiles().remove(name);
                branch.getRepository().markUnsavedChanges();
            } else {
                throw new FileAlreadyExistsException(name);
            }
        }
    }

    @Override
    public void removeFiles(String... names) {
        Branch branch = currentBranch();
        for (String name : names) {
            File file = findFile(branch, name);
            if (file == null) {
                throw new FileNotFoundException(name);
            }
            // TODO (branch status): a removed file that was committed must appear as deleted in branch -s
            branch.getFiles().remove(file);
            if (file.getCommittedContent() != null) {
                branch.getDeletedFiles().add(name);
            }
            branch.getRepository().markUnsavedChanges();
        }
    }

    @Override
    public List<FileItemDTO> listFiles(String... names) {
        Branch branch = currentBranch();
        Set<String> requestedNames = Arrays.stream(names).collect(Collectors.toSet());
        return branch.getFiles().stream()
                .filter(file -> requestedNames.isEmpty() || requestedNames.contains(file.getNameFile()))
                .sorted(Comparator.comparing(File::getNameFile))
                .map(this::toDto)
                .toList();
    }

    @Override
    public String readContent(String name) {
        File file = findFile(currentBranch(), name);
        if (file == null) {
            throw new FileNotFoundException(name);
        }
        // the last saved content, without the pending edits
        return file.getSavedContent();
    }

    @Override
    public void changeFileContent(String name, String content) {
        File file = findFile(currentBranch(), name);
        if (file == null) {
            throw new FileNotFoundException(name);
        }

        // pending edits only: the repository state changes when the file is saved
        file.setContentFile(content);
    }

    @Override
    public void resetFileContent(String name) {
        Branch branch = currentBranch();
        File file = findFile(branch, name);
        if (file == null) {
            throw new FileNotFoundException(name);
        }

        file.setContentFile(file.getSavedContent());
    }

    private FileItemDTO toDto(File file) {
        boolean unsaved = !file.getContentFile().equals(file.getSavedContent());
        return new FileItemDTO(file.getNameFile(), unsaved, file.getLastCommit());
    }

    private Branch currentBranch() {
        Repository repository = repositoryModel.getCurrentRepository();
        if (repository == null || repository.getCurrentBranch() == null) {
            throw new NoRepositoryOpenException();
        }
        return repository.getCurrentBranch();
    }

    // Q&A 12: every artifact has a name, which the database can save
    private void validateName(String name) {
        if (name == null || name.isBlank() || name.length() > File.MAX_NAME_LENGTH) {
            throw new InvalidNameException(name);
        }
    }

    private File findFile(Branch branch, String name) {
        return branch.getFiles().stream()
                .filter(file -> file.getNameFile().equals(name))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean saveFileContent(SaveFileRequest request) {
        Branch branch = currentBranch();
        File file = findFile(branch, request.name());

        if (file == null) {
            throw new FileNotFoundException(request.name());
        }

        file.setContentFile(request.content());
        file.setSavedContent(request.content());
        file.setLastModified(LocalDateTime.now());
        branch.getRepository().markUnsavedChanges();

        return true;
    }
}
