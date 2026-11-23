package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;

// the persistence of the repositories, on the file system or on the database (preferences):
// a location is the path of the file or the name of the repository in the database
public interface RepositoryDataAccessInterface {

    // saves the repository at the location, replacing the repository saved there, if any
    Repository save(Repository repository, String location) throws Exception;

    Repository load(String location) throws Exception;

    boolean exists(String location) throws Exception;

    // the saved repositories the client can show to the user (Q&A 8), none if the client chooses a file
    List<String> listSaved() throws Exception;
}
