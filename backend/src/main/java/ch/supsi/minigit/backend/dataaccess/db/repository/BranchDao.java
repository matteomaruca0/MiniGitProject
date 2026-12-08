package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import com.google.inject.Inject;

public class BranchDao extends AbstractJpaDao<Branch, Long> {
    @Inject
    public BranchDao(JpaManager jpaManager) {
        super(Branch.class, jpaManager);
    }

    //Add search methods for the DB
}
