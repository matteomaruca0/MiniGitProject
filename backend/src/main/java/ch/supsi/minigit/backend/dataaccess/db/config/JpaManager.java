package ch.supsi.minigit.backend.dataaccess.db.config;

import com.google.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.function.Consumer;
import java.util.function.Function;

public class JpaManager {

    private static final String DEFAULT_PERSISTENCE_UNIT_NAME = "minigit-pu";

    private final String persistenceUnitName;

    // created lazily by getEntityManagerFactory(), so the connection to the
    // database is opened only if the database is really used
    private EntityManagerFactory entityManagerFactory;

    // a single instance is shared by the DAOs: it is bound as a singleton in BackendDiModule
    @Inject
    protected JpaManager() {
        this(DEFAULT_PERSISTENCE_UNIT_NAME);
    }

    // allows tests to use a different persistence unit (e.g. the H2 database of the tests)
    public JpaManager(String persistenceUnitName) {
        this.persistenceUnitName = persistenceUnitName;
    }

    public synchronized EntityManagerFactory getEntityManagerFactory() {
        if (entityManagerFactory == null || !entityManagerFactory.isOpen()) {
            entityManagerFactory = Persistence.createEntityManagerFactory(persistenceUnitName);
        }
        return entityManagerFactory;
    }

    public EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /**
     * Executes an operation within a transaction without returning a result.
     */
    public void executeInTransaction(Consumer<EntityManager> action) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            action.accept(em);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Transaction failed", e);
        } finally {
            em.close();
        }
    }

    /**
     * Executes an operation within a transaction and returns a result.
     */
    public <R> R executeInTransactionWithResult(Function<EntityManager, R> action) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R result = action.apply(em);
            tx.commit();
            return result;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Transaction failed", e);
        } finally {
            em.close();
        }
    }

    public synchronized void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}
