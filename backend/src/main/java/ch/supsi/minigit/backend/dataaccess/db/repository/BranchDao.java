package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;

public class BranchDao extends AbstractJpaDao<Branch, Long> {
    protected BranchDao(Class<Branch> entityClass) {
        super(entityClass);
    }

    protected BranchDao(Class<Branch> entityClass, JpaManager jpaManager) {
        super(entityClass, jpaManager);
    }

    //Add search methods for the DB
}
