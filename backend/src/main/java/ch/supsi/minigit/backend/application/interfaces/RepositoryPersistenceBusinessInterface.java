package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface RepositoryPersistenceBusinessInterface {

    List<String> listSavedRepositories();

    boolean repositoryExists(String location);

    boolean isRepositorySaved();

    void open(String location);

    void save();

    void saveAs(String location, boolean overwrite);
}
