package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.entity.Version;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryDaoTest {
    private static JpaManager jpaManager;
    private RepositoryDao repositoryDao;

    @BeforeAll
    static void setUpAll() {
        jpaManager = new JpaManager("minigit-test-pu");
    }

    @AfterAll
    static void tearDownAll() {
        if (jpaManager != null) {
            jpaManager.close();
        }
    }

    @BeforeEach
    void setUp() {
        repositoryDao = new RepositoryDao(jpaManager);

        //clean the db
        for (Repository r : repositoryDao.findAll()) {
            repositoryDao.delete(r);
        }
    }

    // the unsaved changes are a state of the open repository only: they are never a column of the table
    @Test
    void theUnsavedChangesAreNotPersisted() {
        List<?> columns = jpaManager.executeInTransactionWithResult(em -> em.createNativeQuery(
                "SELECT LOWER(COLUMN_NAME) FROM INFORMATION_SCHEMA.COLUMNS WHERE LOWER(TABLE_NAME) = 'repository'")
                .getResultList());

        assertTrue(columns.contains("name"));
        assertFalse(columns.stream().anyMatch(column -> column.toString().contains("unsaved")));

        Repository entity = new Repository("minigit");
        entity.markUnsavedChanges();
        Repository saved = repositoryDao.save(entity);

        assertFalse(repositoryDao.findById(saved.getId()).orElseThrow().hasUnsavedChanges());
    }

    @Test
    void testSaveAndFindById() {
        Repository entity = new Repository("minigit");
        Repository saved = repositoryDao.save(entity);

        assertNotNull(saved.getId());
        assertEquals("minigit", saved.getNameRepo());
        assertNotNull(saved.getBranches());
        assertFalse(saved.getBranches().isEmpty());
        assertEquals("main", saved.getBranches().getFirst().getNameBranch());

        Optional<Repository> found = repositoryDao.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("minigit", found.get().getNameRepo());
    }

    @Test
    void testFindByName(){
        Repository entity = new Repository("minigit");
        Repository saved = repositoryDao.save(entity);

        Optional<Repository> found = repositoryDao.findByName(saved.getNameRepo());
        assertTrue(found.isPresent());
        assertEquals("minigit", found.get().getNameRepo());

        Optional<Repository> notFound = repositoryDao.findByName("non-existent");
        assertTrue(notFound.isEmpty());
    }

    @Test
    void testFindAllAndDelete(){
        Repository entity = repositoryDao.save(new Repository("minigit"));
        Repository entity2 = repositoryDao.save(new Repository("memory"));

        List<Repository> all = repositoryDao.findAll();
        assertTrue(all.size() >= 2);

        repositoryDao.delete(entity2);
        Optional<Repository> deleted = repositoryDao.findByName("memory");
        assertTrue(deleted.isEmpty());

    }

    @Test
    void testSaveAndLoadBranchVersions() {
        // Verifica che un commit valido crei una versione con i dati richiesti e che sia possibile salvarla e recuperarla dal database.
        Repository entity = new Repository("minigit");
        Branch branch = entity.getCurrentBranch();
        Version version = new Version(
                1,
                "initial commit",
                java.util.Map.of("README.md", "hello"),
                branch
        );
        branch.addVersion(version);

        Repository saved = repositoryDao.save(entity);
        Optional<Repository> found = repositoryDao.findById(saved.getId());

        assertTrue(found.isPresent());
        Branch foundBranch = found.get().getCurrentBranch();
        assertEquals(1, foundBranch.getVersions().size());
        assertEquals(1, foundBranch.getVersions().getFirst().getNumber());
        assertEquals("initial commit", foundBranch.getVersions().getFirst().getMessage());
        assertEquals("hello",
                foundBranch.getVersions().getFirst().getFiles().get("README.md"));
    }

}
