package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import com.google.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;
import java.util.Optional;

public class RepositoryDao extends AbstractJpaDao<Repository, Long> {
    @Inject
    public RepositoryDao(JpaManager jpaManager) {
        super(Repository.class, jpaManager);
    }

    public Optional<Repository> findByName(String name) {
        EntityManager em = jpaManager.getEntityManager();
        try {
            return findByName(em, name);
        } finally {
            em.close();
        }
    }

    public List<String> findAllNames() {
        EntityManager em = jpaManager.getEntityManager();
        try {
            return em.createQuery("SELECT e.nameRepo FROM Repository e ORDER BY e.nameRepo", String.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Repository saveAs(Repository repository, String name) {
        return jpaManager.executeInTransactionWithResult(em -> {
            Optional<Repository> existing = findByName(em, name);

            if (existing.isPresent() && repository.getId() != null && repository.getId().equals(existing.get().getId())) {
                repository.setName(name);
                return em.merge(repository);
            }

            existing.ifPresent(saved -> {
                em.remove(saved);
                em.flush();
            });

            Repository copy = repository.copyAs(name);
            em.persist(copy);
            return copy;
        });
    }

    private Optional<Repository> findByName(EntityManager em, String name) {
        try {
            return Optional.of(em.createQuery(
                            "SELECT e FROM Repository e WHERE e.nameRepo = :name", Repository.class)
                    .setParameter("name", name)
                    .getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
