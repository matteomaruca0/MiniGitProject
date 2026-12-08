package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;
import com.google.inject.Inject;

import java.util.List;

public class RepositoryDbDataAccess implements RepositoryDataAccessInterface {

    private final RepositoryDao repositoryDao;

    @Inject
    protected RepositoryDbDataAccess(RepositoryDao repositoryDao) {
        this.repositoryDao = repositoryDao;
    }

    // the location is the name of the repository
    @Override
    public Repository save(Repository repository, String repositoryName) throws Exception {
        return this.repositoryDao.saveAs(repository, repositoryName);
    }

    @Override
    public Repository load(String repositoryName) throws Exception {
        return repositoryDao.findByName(repositoryName).orElseThrow();
    }

    @Override
    public boolean exists(String repositoryName) throws Exception {
        return repositoryDao.findByName(repositoryName).isPresent();
    }

    @Override
    public List<String> listSaved() throws Exception {
        return repositoryDao.findAllNames();
    }
}
