package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;

import java.util.List;

public class RepositoryDbDataAccess implements RepositoryDataAccessInterface {

    private static RepositoryDbDataAccess myself;

    private final RepositoryDao repositoryDao;

    protected RepositoryDbDataAccess() {
        this.repositoryDao = new RepositoryDao();
    }

    public static RepositoryDbDataAccess getInstance(){
        if (myself == null)
            myself = new RepositoryDbDataAccess();

        return myself;
    }

    @Override
    public boolean saveAs(Repository repository, String destination) throws Exception {
        repository.setName(destination);
        return this.save(repository);
    }

    @Override
    public boolean save(Repository repository) throws Exception {
        Repository saved = this.repositoryDao.save(repository);
        return saved != null;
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
    public List<String> listNames() throws Exception {
        return repositoryDao.findAll().stream()
                .map(Repository::getNameRepo)
                .toList();
    }
}
