package ch.supsi.minigit.backend.business.service;

import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.exceptions.FileNotFoundException;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileServiceTest {

    @Test
    void addFilesCreatesEmptyFileWithTimestamp() {
        Repository repository = new Repository("minigit");
        RepositoryModel repositoryModel = new RepositoryModel(null);
        repositoryModel.setCurrentRepository(repository);
        FileService service = new FileService(repositoryModel);

        LocalDateTime before = LocalDateTime.now();
        service.addFiles("README.md");
        LocalDateTime after = LocalDateTime.now();

        File file = repository.getCurrentBranch().getFiles().getFirst();
        assertEquals("", file.getContentFile());
        assertFalse(file.getLastModified().isBefore(before));
        assertFalse(file.getLastModified().isAfter(after));
    }

    @Test
    void addFilesUpdatesTimestampWithoutChangingContent() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        RepositoryModel repositoryModel = new RepositoryModel(null);
        repositoryModel.setCurrentRepository(repository);
        FileService service = new FileService(repositoryModel);
        LocalDateTime previousTimestamp = file.getLastModified();

        service.addFiles("README.md");

        assertEquals("content", file.getContentFile());
        assertTrue(file.getLastModified().isAfter(previousTimestamp)
                || file.getLastModified().isEqual(previousTimestamp));
    }

    @Test
    void removeFilesThrowsForMissingFile() {
        RepositoryModel repositoryModel = new RepositoryModel(null);
        repositoryModel.setCurrentRepository(new Repository("minigit"));
        FileService service = new FileService(repositoryModel);

        assertThrows(FileNotFoundException.class, () -> service.removeFiles("missing.txt"));
    }

    @Test
    void listFilesMapsEntityToDto() {
        Repository repository = new Repository("minigit");
        File file = new File("README.md", "content", repository.getCurrentBranch());
        repository.getCurrentBranch().addFile(file);
        RepositoryModel repositoryModel = new RepositoryModel(null);
        repositoryModel.setCurrentRepository(repository);

        List<FileItemDTO> items = new FileService(repositoryModel).listFiles();

        assertEquals(List.of(new FileItemDTO("README.md", true, file.getLastModified())), items);
    }
}
