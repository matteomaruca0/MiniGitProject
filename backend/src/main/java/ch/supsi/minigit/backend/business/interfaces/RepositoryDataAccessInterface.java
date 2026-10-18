package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;

public interface RepositoryDataAccessInterface {
    boolean save(Repository repository) throws Exception;
    Repository load(String repositoryName) throws Exception;
    boolean exists(String repositoryName) throws Exception;
    List<String> listNames(String persistenceMode) throws Exception;
}
