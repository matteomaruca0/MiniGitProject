package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;

public class FileDao extends AbstractJpaDao<File, Long> {

    protected FileDao(Class<File> entityClass) {
        super(entityClass);
    }

    protected FileDao(Class<File> entityClass, JpaManager jpaManager) {
        super(entityClass, jpaManager);
    }

    //Add search methods for the DB
}
