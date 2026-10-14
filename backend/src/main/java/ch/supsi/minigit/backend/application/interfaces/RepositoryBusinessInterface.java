package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

public interface RepositoryBusinessInterface {

    void setCurrentRepository(Repository currentRepository);
    Repository getCurrentRepository();

    void newRepository(String nameRepository);
    void saveRepository();
}
