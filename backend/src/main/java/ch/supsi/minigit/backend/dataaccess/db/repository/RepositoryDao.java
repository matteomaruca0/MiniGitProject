package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;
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
            return findByName(em, name);
        } finally {
            em.close();
        }
    }

    // the names of the saved repositories, in alphabetical order (Q&A 8: the GUI shows them in the chooser)
    public List<String> findAllNames() {
        EntityManager em = jpaManager.getEntityManager();
        try {
            return em.createQuery("SELECT e.nameRepo FROM Repository e ORDER BY e.nameRepo", String.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Saves the repository under the given name, in a single transaction:
     * <ul>
     *     <li>if it is the repository already saved under that name, it is updated;</li>
     *     <li>otherwise a copy of it is saved under that name, replacing the repository saved with the same name, if any
     *     (the client has asked the user to overwrite it): the repository saved under the old name is not renamed.</li>
     * </ul>
     *
     * @return the saved repository, with the ids of the database
     */
    public Repository saveAs(Repository repository, String name) {
        return jpaManager.executeInTransactionWithResult(em -> {
            Optional<Repository> existing = findByName(em, name);

            if (existing.isPresent() && repository.getId() != null && repository.getId().equals(existing.get().getId())) {
                repository.setName(name);
                return em.merge(repository);
            }

            existing.ifPresent(saved -> {
                em.remove(saved);
                // the name is unique: the old repository is deleted before the new one is inserted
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
