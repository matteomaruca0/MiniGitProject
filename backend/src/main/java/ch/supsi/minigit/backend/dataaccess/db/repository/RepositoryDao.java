package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;

public class RepositoryDao extends AbstractJpaDao<Repository, Long> {
    public RepositoryDao() {
        super(Repository.class);
    }

    public RepositoryDao(JpaManager jpaManager) {
        super(Repository.class, jpaManager);
    }

    //Add search methods for the DB
}
