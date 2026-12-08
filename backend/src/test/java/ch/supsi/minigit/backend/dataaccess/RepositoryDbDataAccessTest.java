package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryDbDataAccessTest {

    private static JpaManager jpaManager;

    private static RepositoryDbDataAccess repositoryDbDataAccess;

    @BeforeAll
    static void setUpAll() {
        jpaManager = new JpaManager("minigit-test-pu");
        repositoryDbDataAccess = new RepositoryDbDataAccess(new RepositoryDao(jpaManager));
    }

    @AfterAll
    static void tearDownAll() {
        jpaManager.close();
    }

    // the repositories are deleted with their branches, files and versions (cascade)
    @BeforeEach
    void cleanDatabase() {
        RepositoryDao repositoryDao = new RepositoryDao(jpaManager);
        for (Repository repository : repositoryDao.findAll()) {
            repositoryDao.delete(repository);
        }
    }

    // a new repository is saved under the given name
    @Test
    public void saveTest() throws Exception {
        Repository saved = repositoryDbDataAccess.save(new Repository(null), "repo-save");

        assertNotNull(saved.getId());
        assertEquals("repo-save", saved.getNameRepo());
        assertTrue(repositoryDbDataAccess.exists("repo-save"));
    }

    // saving again under the same name updates the same repository
    @Test
    public void saveAgainTest() throws Exception {
        Repository repository = repositoryDbDataAccess.save(new Repository(null), "repo-save");
        Long id = repository.getId();

        repository.addBranch(new Branch("sprint/01", repository));
        repository = repositoryDbDataAccess.save(repository, "repo-save");

        assertEquals(id, repository.getId());
        assertEquals(List.of("repo-save"), repositoryDbDataAccess.listSaved());
        assertEquals(2, repositoryDbDataAccess.load("repo-save").getBranches().size());
    }

    @Test
    public void loadTest() throws Exception {
        Repository repository = repositoryDbDataAccess.save(new Repository(null), "repo-load");
        repository.addBranch(new Branch("sprint/01", repository));
        repositoryDbDataAccess.save(repository, "repo-load");

        Repository loaded = repositoryDbDataAccess.load("repo-load");

        assertEquals("repo-load", loaded.getNameRepo());
        assertEquals(2, loaded.getBranches().size());
        assertTrue(loaded.getBranches().contains(new Branch("sprint/01", loaded)));
    }

    // save as: the repository saved under the old name is not renamed (Q&A: no rename)
    @Test
    public void saveAsAnotherNameSavesACopy() throws Exception {
        Repository original = repositoryDbDataAccess.save(new Repository(null), "original");
        original.getCurrentBranch().addFile(new File("a.txt", "hello", original.getCurrentBranch()));
        original.getCurrentBranch().commit("first", List.of("a.txt"));

        Repository copy = repositoryDbDataAccess.save(original, "copy");

        assertNotEquals(original.getId(), copy.getId());
        assertEquals(List.of("copy", "original"), repositoryDbDataAccess.listSaved());

        Repository loadedCopy = repositoryDbDataAccess.load("copy");
        assertEquals("main", loadedCopy.getCurrentBranchName());
        assertEquals("hello", loadedCopy.getCurrentBranch().getFiles().getFirst().getContentFile());
        assertEquals(1, loadedCopy.getCurrentBranch().getVersions().size());
    }

    // save as over an existing repository, confirmed by the user: it is replaced
    @Test
    public void saveAsAnExistingNameReplacesIt() throws Exception {
        Repository existing = new Repository(null);
        existing.addBranch(new Branch("old-branch", existing));
        repositoryDbDataAccess.save(existing, "repo");

        Repository other = new Repository(null);
        other.addBranch(new Branch("new-branch", other));
        repositoryDbDataAccess.save(other, "repo");

        Repository loaded = repositoryDbDataAccess.load("repo");
        assertEquals(List.of("repo"), repositoryDbDataAccess.listSaved());
        assertTrue(loaded.findBranchByName("new-branch").isPresent());
        assertTrue(loaded.findBranchByName("old-branch").isEmpty());
    }

    @Test
    public void theSavedRepositoriesAreInAlphabeticalOrder() throws Exception {
        assertEquals(List.of(), repositoryDbDataAccess.listSaved());

        repositoryDbDataAccess.save(new Repository(null), "b");
        repositoryDbDataAccess.save(new Repository(null), "a");

        assertEquals(List.of("a", "b"), repositoryDbDataAccess.listSaved());
    }
}
