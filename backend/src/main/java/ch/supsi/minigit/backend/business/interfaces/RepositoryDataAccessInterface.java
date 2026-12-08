package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;

public interface RepositoryDataAccessInterface {

    Repository save(Repository repository, String location) throws Exception;

    Repository load(String location) throws Exception;

    boolean exists(String location) throws Exception;

    List<String> listSaved() throws Exception;
}
