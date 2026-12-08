package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.RepositoryBusinessInterface;
import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import com.google.inject.Inject;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

//Chiedere se i metodi vanno lasciati al file anche se in realta li aggiungiamo al branch
public class FileService implements FileBusinessInterface {
    private final RepositoryBusinessInterface repositoryModel;

    @Inject
    protected FileService(RepositoryBusinessInterface repositoryModel) {
        this.repositoryModel = repositoryModel;
    }

    @Override
    public void addFiles(String... names) {
        Branch branch = currentBranch();
        for (String name : names) {
            validateName(name);
            File file = findFile(branch, name);
            if (file == null) {
                branch.addFile(new File(name, "", branch));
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
            branch.removeFile(file);
            branch.getRepository().markUnsavedChanges();
        }
    }

    @Override
    public List<File> listFiles(String... names) {
        Branch branch = currentBranch();
        Set<String> requestedNames = Arrays.stream(names).collect(Collectors.toSet());
        return branch.getFiles().stream()
                .filter(file -> requestedNames.isEmpty() || requestedNames.contains(file.getNameFile()))
                .sorted(Comparator.comparing(File::getNameFile))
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

    @Override
    public boolean hasPendingEdits(File file) {
        // modifiche scritte nell'editor ma né salvate né annullate
        return !file.getContentFile().equals(file.getSavedContent());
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
    public boolean saveFileContent(String name, String content) {
        Branch branch = currentBranch();
        File file = findFile(branch, name);

        if (file == null) {
            throw new FileNotFoundException(name);
        }

        file.setContentFile(content);
        file.setSavedContent(content);
        file.setLastModified(LocalDateTime.now());
        branch.getRepository().markUnsavedChanges();

        return true;
    }
}
