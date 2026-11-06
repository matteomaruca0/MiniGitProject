package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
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

    @Test
    void addFilesCreatesEmptyFileWithTimestamp() {
        Repository repository = new Repository("minigit");
        RepositoryModel repositoryModel = RepositoryModel.getInstance();
        repositoryModel.setCurrentRepository(repository);
        FileService service = FileService.getInstance();

        LocalDateTime before = LocalDateTime.now();
        service.addFiles("README.md");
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
        RepositoryModel repositoryModel = RepositoryModel.getInstance();
        repositoryModel.setCurrentRepository(repository);
        FileService service = FileService.getInstance();
        LocalDateTime previousTimestamp = file.getLastModified();
        int previousFileCount = repository.getCurrentBranch().getFiles().size();

        assertThrows(FileAlreadyExistsException.class, () -> service.addFiles("README.md"));

        assertEquals("content", file.getContentFile());
        assertEquals(previousTimestamp, file.getLastModified());
        assertEquals(previousFileCount, repository.getCurrentBranch().getFiles().size());
    }

    @Test
    void addFilesMarksTheRepositoryAsUnsaved() {
        Repository repository = new Repository("minigit");
        RepositoryModel.getInstance().setCurrentRepository(repository);

        FileService.getInstance().addFiles("README.md");

        assertTrue(repository.hasUnsavedChanges());
    }

    @Test
    void addFilesThrowsForBlankOrTooLongNamesWithoutAddingThem() {
        Repository repository = new Repository("minigit");
        RepositoryModel.getInstance().setCurrentRepository(repository);
        FileService service = FileService.getInstance();

        assertThrows(InvalidNameException.class, () -> service.addFiles(""));
        assertThrows(InvalidNameException.class, () -> service.addFiles("   "));
        assertThrows(InvalidNameException.class, () -> service.addFiles((String) null));
        assertThrows(InvalidNameException.class, () -> service.addFiles("a".repeat(File.MAX_NAME_LENGTH + 1)));

        assertTrue(repository.getCurrentBranch().getFiles().isEmpty());
        assertFalse(repository.hasUnsavedChanges());
    }

    @Test
    void addFilesAcceptsTheLongestName() {
        Repository repository = new Repository("minigit");
        RepositoryModel.getInstance().setCurrentRepository(repository);

        FileService.getInstance().addFiles("a".repeat(File.MAX_NAME_LENGTH));

        assertEquals(1, repository.getCurrentBranch().getFiles().size());
    }

    @Test
    void addFilesThrowsWithoutAnOpenRepository() {
        RepositoryModel.getInstance().setCurrentRepository(null);

        assertThrows(NoRepositoryOpenException.class, () -> FileService.getInstance().addFiles("README.md"));
    }

    @Test
    void removeFilesThrowsForMissingFile() {
        RepositoryModel repositoryModel = RepositoryModel.getInstance();
        repositoryModel.setCurrentRepository(new Repository("minigit"));
        FileService service = FileService.getInstance();

        assertThrows(FileNotFoundException.class, () -> service.removeFiles("missing.txt"));
    }

    @Test
    void listFilesMapsEntityToDto() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        RepositoryModel repositoryModel = RepositoryModel.getInstance();
        repositoryModel.setCurrentRepository(repository);

        List<FileItemDTO> items = FileService.getInstance().listFiles();

        // saved and never committed
        assertEquals(List.of(new FileItemDTO("README.md", false, null)), items);
    }

    @Test
    void saveFileContentUpdatesContentAndTimestamp() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "old content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        RepositoryModel.getInstance().setCurrentRepository(repository);
        FileService service = FileService.getInstance();
        LocalDateTime previousTimestamp = file.getLastModified();

        LocalDateTime before = LocalDateTime.now();
        assertTrue(service.saveFileContent(new SaveFileRequest("README.md", "new content")));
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
        RepositoryModel.getInstance().setCurrentRepository(new Repository("minigit"));
        FileService service = FileService.getInstance();

        assertThrows(
                FileNotFoundException.class,
                () -> service.saveFileContent(new SaveFileRequest("missing.txt", "content"))
        );
    }

    @Test
    void resetFileContentRestoresLastSavedContent() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "saved content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        RepositoryModel.getInstance().setCurrentRepository(repository);
        FileService service = FileService.getInstance();

        service.saveFileContent(new SaveFileRequest("README.md", "new saved content"));
        file.setContentFile("temporary editor content");

        service.resetFileContent("README.md");

        assertEquals("new saved content", file.getContentFile());
        assertEquals("new saved content", file.getSavedContent());
        assertTrue(repository.hasUnsavedChanges());
    }
}
