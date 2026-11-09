package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryDbDataAccessTest {

    private RepositoryDbDataAccess repositoryDbDataAccess = RepositoryDbDataAccess.getInstance();
    private static JpaManager jpaManager;

    @BeforeAll
    static void setUpAll() {
        JpaManager.setPersistenceUnitName("minigit-test-pu");
        jpaManager = JpaManager.getInstance();
    }

    @BeforeEach
    void cleanDatabase() {
        EntityManager entityManager = jpaManager.getEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();

        try {
            transaction.begin();

            // Interrompe il riferimento Repository -> Branch.
            entityManager.createQuery(
                    "UPDATE Repository r SET r.currentBranchName = NULL"
            ).executeUpdate();

            // Ora i branch possono essere eliminati.
            entityManager.createQuery(
                    "DELETE FROM Branch b"
            ).executeUpdate();

            entityManager.createQuery(
                    "DELETE FROM Repository r"
            ).executeUpdate();

            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            entityManager.close();
        }
    }

    //saveAs
    @Test
    public void saveAsTest() throws Exception{
        //new repository
        Repository repository = new Repository(null);

        //save as
        assertNotNull(repositoryDbDataAccess.saveAs(repository, "repo-save-as"));

        //verify the repo's name
        assertEquals("repo-save-as", repository.getNameRepo());
    }

    //save
    @Test
    public void saveTest() throws Exception{
        //new repository
        Repository repository = new Repository(null);

        //save as
        repository = repositoryDbDataAccess.saveAs(repository, "repo-save");
        assertNotNull(repository);

        Long id = repository.getId();

        //modify
        repository.addBranch(new Branch("sprint/01", repository));

        //save
        repository = repositoryDbDataAccess.save(repository);
        assertNotNull(repository);
        assertEquals(id , repository.getId());
    }

    //load
    @Test
    public void loadTest() throws Exception {
        //new repository
        Repository repository = new Repository(null);

        //save as
        repository = repositoryDbDataAccess.saveAs(repository, "repo-load");
        assertNotNull(repository);

        Long id = repository.getId();

        //modify
        repository.addBranch(new Branch("sprint/01", repository));

        //save
        repository = repositoryDbDataAccess.save(repository);
        assertNotNull(repository);

        //load
        Repository loaded = repositoryDbDataAccess.load("repo-load");

        assertNotNull(loaded);
        assertEquals(id , repository.getId());
        assertEquals("repo-load", loaded.getNameRepo());
        assertEquals(2, repository.getBranches().size());
        assertTrue(loaded.getBranches().contains(new Branch("sprint/01", loaded)));
    }

}
