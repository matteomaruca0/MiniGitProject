package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

public interface RepositoryDataAccessInterface {
    void save(Repository repository) throws Exception;
    Repository load(String repositoryName) throws Exception;
}
