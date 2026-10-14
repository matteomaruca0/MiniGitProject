package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

public interface RepositoryDataAccessInterface {
    void save(Repository repository, String persistenceMode) throws Exception;
    Repository load(String repositoryName, String persistenceMode) throws Exception;
}
