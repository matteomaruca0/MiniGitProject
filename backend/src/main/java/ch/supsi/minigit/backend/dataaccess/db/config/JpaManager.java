package ch.supsi.minigit.backend.dataaccess.db.config;

import com.google.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JpaManager {

    private static final String DEFAULT_PERSISTENCE_UNIT_NAME = "minigit-pu";

    // Kept in a static field: JUL holds loggers only weakly, so the level could otherwise be lost.
    private static final Logger HIBERNATE_LOGGER = Logger.getLogger("org.hibernate");

    static {
        HIBERNATE_LOGGER.setLevel(Level.OFF);
    }

    private final String persistenceUnitName;

    private EntityManagerFactory entityManagerFactory;

    @Inject
    protected JpaManager() {
        this(DEFAULT_PERSISTENCE_UNIT_NAME);
    }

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
