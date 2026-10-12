package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;

public class RepositoryDao extends AbstractJpaDao<Repository, Long> {
    protected RepositoryDao(Class<Repository> entityClass) {
        super(entityClass);
    }

    protected RepositoryDao(Class<Repository> entityClass, JpaManager jpaManager) {
        super(entityClass, jpaManager);
    }

    //Add search methods for the DB
}
