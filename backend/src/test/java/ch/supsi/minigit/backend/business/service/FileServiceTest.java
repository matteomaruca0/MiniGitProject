package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileAlreadyExistsException;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.InvalidNameException;
import ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileServiceTest {

    // the service works on the repository open in its model
    private final RepositoryModel repositoryModel = new RepositoryModel() {};

    private final FileService fileService = new FileService(this.repositoryModel);

    @Test
    void addFilesCreatesEmptyFileWithTimestamp() {
        Repository repository = new Repository("minigit");
        this.repositoryModel.setCurrentRepository(repository);

        LocalDateTime before = LocalDateTime.now();
        this.fileService.addFiles("README.md");
        LocalDateTime after = LocalDateTime.now();

        File file = repository.getCurrentBranch().getFiles().getFirst();
        assertEquals("", file.getContentFile());
        assertFalse(file.getLastModified().isBefore(before));
        assertFalse(file.getLastModified().isAfter(after));
    }

    @Test
    void addFilesThrowsForExistingFileWithoutChangingIt() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        this.repositoryModel.setCurrentRepository(repository);
        LocalDateTime previousTimestamp = file.getLastModified();
        int previousFileCount = repository.getCurrentBranch().getFiles().size();

        assertThrows(FileAlreadyExistsException.class, () -> this.fileService.addFiles("README.md"));

        assertEquals("content", file.getContentFile());
        assertEquals(previousTimestamp, file.getLastModified());
        assertEquals(previousFileCount, repository.getCurrentBranch().getFiles().size());
    }

    @Test
    void addFilesMarksTheRepositoryAsUnsaved() {
        Repository repository = new Repository("minigit");
        this.repositoryModel.setCurrentRepository(repository);

        this.fileService.addFiles("README.md");

        assertTrue(repository.hasUnsavedChanges());
    }

    @Test
    void addFilesThrowsForBlankOrTooLongNamesWithoutAddingThem() {
        Repository repository = new Repository("minigit");
        this.repositoryModel.setCurrentRepository(repository);

        assertThrows(InvalidNameException.class, () -> this.fileService.addFiles(""));
        assertThrows(InvalidNameException.class, () -> this.fileService.addFiles("   "));
        assertThrows(InvalidNameException.class, () -> this.fileService.addFiles((String) null));
        assertThrows(InvalidNameException.class, () -> this.fileService.addFiles("a".repeat(File.MAX_NAME_LENGTH + 1)));

        assertTrue(repository.getCurrentBranch().getFiles().isEmpty());
        assertFalse(repository.hasUnsavedChanges());
    }

    @Test
    void addFilesAcceptsTheLongestName() {
        Repository repository = new Repository("minigit");
        this.repositoryModel.setCurrentRepository(repository);

        this.fileService.addFiles("a".repeat(File.MAX_NAME_LENGTH));

        assertEquals(1, repository.getCurrentBranch().getFiles().size());
    }

    @Test
    void addFilesThrowsWithoutAnOpenRepository() {
        this.repositoryModel.setCurrentRepository(null);

        assertThrows(NoRepositoryOpenException.class, () -> this.fileService.addFiles("README.md"));
    }

    @Test
    void removeFilesThrowsForMissingFile() {
        this.repositoryModel.setCurrentRepository(new Repository("minigit"));

        assertThrows(FileNotFoundException.class, () -> this.fileService.removeFiles("missing.txt"));
    }

    @Test
    void listFilesReturnsTheFilesOfTheCurrentBranchInAlphabeticalOrder() {
        Repository repository = new Repository("minigit");
        File readme = new File("README.md", "content", repository.getCurrentBranch());
        File app = new File("App.java", "content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(readme);
        repository.getCurrentBranch().addFile(app);
        this.repositoryModel.setCurrentRepository(repository);

        assertEquals(List.of(app, readme), this.fileService.listFiles());
        assertEquals(List.of(readme), this.fileService.listFiles("README.md"));
    }

    @Test
    void aFileHasPendingEditsUntilTheyAreSavedOrReset() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "saved content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        this.repositoryModel.setCurrentRepository(repository);

        assertFalse(this.fileService.hasPendingEdits(file));

        this.fileService.changeFileContent("README.md", "typed in the editor");
        assertTrue(this.fileService.hasPendingEdits(file));

        this.fileService.resetFileContent("README.md");
        assertFalse(this.fileService.hasPendingEdits(file));
    }

    @Test
    void saveFileContentUpdatesContentAndTimestamp() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "old content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        this.repositoryModel.setCurrentRepository(repository);
        LocalDateTime previousTimestamp = file.getLastModified();

        LocalDateTime before = LocalDateTime.now();
        assertTrue(this.fileService.saveFileContent("README.md", "new content"));
        LocalDateTime after = LocalDateTime.now();

        assertEquals("new content", file.getContentFile());
        assertEquals("new content", file.getSavedContent());
        assertTrue(repository.hasUnsavedChanges());
        assertFalse(file.getLastModified().isBefore(before));
        assertFalse(file.getLastModified().isAfter(after));
        assertFalse(file.getLastModified().isBefore(previousTimestamp));
    }

    @Test
    void saveFileContentThrowsForMissingFile() {
        this.repositoryModel.setCurrentRepository(new Repository("minigit"));

        assertThrows(
                FileNotFoundException.class,
                () -> this.fileService.saveFileContent("missing.txt", "content")
        );
    }

    @Test
    void resetFileContentRestoresLastSavedContent() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "saved content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        this.repositoryModel.setCurrentRepository(repository);

        this.fileService.saveFileContent("README.md", "new saved content");
        file.setContentFile("temporary editor content");

        this.fileService.resetFileContent("README.md");

        assertEquals("new saved content", file.getContentFile());
        assertEquals("new saved content", file.getSavedContent());
        assertTrue(repository.hasUnsavedChanges());
    }
}
