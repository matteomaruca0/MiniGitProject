package ch.supsi.minigit.backend.application.interfaces;

public interface RepositoryControllerInterface {
    boolean newRepository(String nameRepo);
    boolean saveRepository();
    boolean isOpenRepo();
}
