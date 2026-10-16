package ch.supsi.minigit.frontend.model;

public interface RepositoryEventHandler {
    void createNewRepository(String nameRepository);
    void saveRepository();
}
