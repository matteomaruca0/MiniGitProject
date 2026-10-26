package ch.supsi.minigit.backend.dataaccess.db.repository;

import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.dataaccess.db.config.AbstractJpaDao;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;

public class FileDao extends AbstractJpaDao<File, Long> {

    public FileDao() {
        super(File.class);
    }

    public FileDao(JpaManager jpaManager) {
        super(File.class, jpaManager);
    }

    //Add search methods for the DB
}
