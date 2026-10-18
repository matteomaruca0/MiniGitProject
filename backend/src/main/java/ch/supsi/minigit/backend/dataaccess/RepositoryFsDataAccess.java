package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;

import java.util.List;

public class RepositoryFsDataAccess implements RepositoryDataAccessInterface {

    private static RepositoryFsDataAccess myself;

    protected RepositoryFsDataAccess() {
    }

    public static RepositoryFsDataAccess getInstance(){
        if (myself == null)
            myself = new RepositoryFsDataAccess();

        return myself;
    }

    //TODO
    @Override
    public boolean save(Repository repository) throws Exception {
        return false;
    }

    //TODO
    @Override
    public Repository load(String repositoryName) throws Exception {
        return null;
    }

    //TODO
    @Override
    public boolean exists(String repositoryName) throws Exception {
        return false;
    }

    //TODO
    @Override
    public List<String> listNames(String persistenceMode) throws Exception {
        return List.of();
    }
}
