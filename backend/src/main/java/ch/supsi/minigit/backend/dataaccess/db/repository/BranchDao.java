package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;

public class BranchDao extends AbstractJpaDao<Branch, Long> {
    public BranchDao() {
        super(Branch.class);
    }

    //Viene usato per i test
    public BranchDao(JpaManager jpaManager) {
        super(Branch.class, jpaManager);
    }

    //Add search methods for the DB
}
