package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryFsDataAccessTest {

    @TempDir
    Path tmpDir;

    private final RepositoryFsDataAccess repositoryFsDataAccess = RepositoryFsDataAccess.getInstance();

    // the name of the repository is the one of the file
    @Test
    public void saveTest() throws Exception {
        Path repositoryPath = tmpDir.resolve("repo.json");
        Repository repository = new Repository(null);

        assertNotNull(repositoryFsDataAccess.save(repository, repositoryPath.toString()));

        assertEquals("repo", repository.getNameRepo());
        assertTrue(Files.exists(repositoryPath));
    }

    @Test
    public void theExtensionIsAddedIfMissing() throws Exception {
        Repository repository = new Repository(null);

        repositoryFsDataAccess.save(repository, tmpDir.resolve("repo").toString());

        assertTrue(Files.exists(tmpDir.resolve("repo.json")));
        assertEquals("repo", repository.getNameRepo());
    }

    @Test
    public void existsTest() throws Exception {
        assertFalse(repositoryFsDataAccess.exists(tmpDir.resolve("repo.json").toString()));

        repositoryFsDataAccess.save(new Repository(null), tmpDir.resolve("repo.json").toString());

        assertTrue(repositoryFsDataAccess.exists(tmpDir.resolve("repo.json").toString()));
        assertTrue(repositoryFsDataAccess.exists(tmpDir.resolve("repo").toString()));
    }

    // saving again at the same path overwrites the file
    @Test
    public void loadTest() throws Exception {
        Path repositoryPath = tmpDir.resolve("repo.json");
        Repository repository = new Repository(null);
        repositoryFsDataAccess.save(repository, repositoryPath.toString());

        repository.addBranch(new Branch("sprint/01", repository));
        repositoryFsDataAccess.save(repository, repositoryPath.toString());

        Repository loaded = repositoryFsDataAccess.load(repositoryPath.toString());

        assertNotNull(loaded);
        assertEquals("repo", loaded.getNameRepo());
        assertTrue(loaded.getBranches().contains(new Branch("sprint/01", loaded)));
    }

    // like save and exists: the CLI opens with the same name/path it saved with
    @Test
    public void theExtensionCanBeLeftOutWhenLoading() throws Exception {
        repositoryFsDataAccess.save(new Repository(null), tmpDir.resolve("repo").toString());

        Repository loaded = repositoryFsDataAccess.load(tmpDir.resolve("repo").toString());

        assertEquals("repo", loaded.getNameRepo());
    }

    @Test
    public void aFailedSaveKeepsTheNameOfTheRepository() {
        Repository repository = new Repository("old");
        String destination = tmpDir.resolve("missing-dir").resolve("repo.json").toString();

        assertThrows(Exception.class, () -> repositoryFsDataAccess.save(repository, destination));
        assertEquals("old", repository.getNameRepo());
    }

    // Q&A 8: with the file system the GUI chooses the file
    @Test
    public void thereIsNoListOfTheSavedRepositories() {
        assertEquals(List.of(), repositoryFsDataAccess.listSaved());
    }
}
