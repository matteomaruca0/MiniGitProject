package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.ExampleEntity;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.Optional;

public class RepositoryDao extends AbstractJpaDao<Repository, Long> {
    public RepositoryDao() {
        super(Repository.class);
    }

    public RepositoryDao(JpaManager jpaManager) {
        super(Repository.class, jpaManager);
    }

    //Add search methods for the DB
    public Optional<Repository> findByName(String name) {
        EntityManager em = jpaManager.getEntityManager();
        try {
            Repository entity = em.createQuery(
                            "SELECT e FROM Repository e WHERE e.nameRepo = :name", Repository.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return Optional.of(entity);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }
}
